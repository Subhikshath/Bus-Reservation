package mini.projectt.BusReservation.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mini.projectt.BusReservation.dto.adminDTO.TripDTO;
import mini.projectt.BusReservation.dto.adminDTO.TripSeatResponseDTO;
import mini.projectt.BusReservation.enums.SeatStatus;
import mini.projectt.BusReservation.enums.TripType;
// import mini.projectt.BusReservation.model.*;
import mini.projectt.BusReservation.repository.*;
import mini.projectt.BusReservation.service.seat.GenderRestrictionValidator;

import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.bus.BusSeat;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripSeat;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SeatService {
private BusSeatRepository busSeatRepository;
    @Autowired
    private   TripSeatRepository tripSeatRepository;

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final TripRepository tripRepository;

    @Autowired
private GenderRestrictionValidator genderValidator;

    @Autowired
    private PricingService pricingService;


    @PersistenceContext
    private EntityManager entityManager;





    // NOTE: Removed in-memory maps - all validation now uses database fields
    // (holdUserId, holdExpiry, status from TripSeat entity)

    private static final double EARLY_BOOKING_DISCOUNT = 0.9;
    private static final double LAST_MINUTE_SURCHARGE = 1.2;
    private static final double WINDOW_SEAT_MULTIPLIER = 1.15;
    private static final double LOWER_SLEEPER_MULTIPLIER = 1.25;
    private static final double OCCUPANCY_SURGE_MULTIPLIER = 1.4;
    private static final double WEEKEND_HOLIDAY_MULTIPLIER = 1.5;



    private static final Set<LocalDate> HOLIDAYS = Set.of(
            LocalDate.of(2025, 1, 1),
            LocalDate.of(2025, 12, 25)
    );

    public SeatService(TripSeatRepository tripSeatRepository,
                       BookingRepository bookingRepository,
                       UserRepository userRepository,
                       TripRepository tripRepository,
                       EntityManager entityManager) {
        this.tripSeatRepository = tripSeatRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.tripRepository = tripRepository;
        this.entityManager = entityManager;
    }

    /* ---------------- FETCH ---------------- */
    public List<TripSeat> getAllSeats() {
        return tripSeatRepository.findAll();
    }

    /**
     * Mapper method to convert TripSeat entity to TripSeatResponseDTO
     * Safely accesses Trip and Bus relationships within service layer
     */
    @Transactional(readOnly = true)
    private TripSeatResponseDTO mapToDTO(TripSeat seat) {
        Trip trip = seat.getTrip();
        Bus bus = seat.getBus();

        return new TripSeatResponseDTO(
                seat.getId(),
                seat.getSeatNumber(),
                seat.getSeatType(),
                seat.getSeatPosition(),
                seat.getSeatRow(),
                seat.getSeatLevel(),
                seat.getSeatBatch(),
                seat.getStatus() != null ? seat.getStatus().name() : null,
                seat.getPassengerGender(),
                trip != null ? trip.getId() : null,
                trip != null ? trip.getSource() : null,
                trip != null ? trip.getDestination() : null,
                trip != null ? trip.getTravelDate() : null,
                bus != null ? bus.getId() : null,
                bus != null ? bus.getBusName() : null,
                bus != null ? bus.getBusType() : null,
                seat.getHoldExpiry()
        );
    }

    // Internal methods that return entities (for internal service use)
    @Transactional(readOnly = true)
    private List<TripSeat> getSeatsByTripInternal(Long tripId) {
        return tripSeatRepository.findByTrip_Id(tripId);
    }

    @Transactional(readOnly = true)
    private List<TripSeat> getAvailableSeatsByTripInternal(Long tripId) {
        return tripSeatRepository.findByTrip_IdAndStatus(tripId, SeatStatus.AVAILABLE);
    }

    // Public methods that return DTOs (for controller endpoints)
    @Transactional(readOnly = true)
    public List<TripSeatResponseDTO> getSeatsByTrip(Long tripId) {
        List<TripSeat> seats = tripSeatRepository.findByTrip_Id(tripId);
        return seats.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TripSeatResponseDTO> getAvailableSeatsByTrip(Long tripId) {
        List<TripSeat> seats = tripSeatRepository.findByTrip_IdAndStatus(tripId, SeatStatus.AVAILABLE);
        return seats.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TripSeatResponseDTO> getBookedSeatsByTrip(Long tripId) {
        List<TripSeat> seats = tripSeatRepository.findByTrip_IdAndStatus(tripId, SeatStatus.BOOKED);
        return seats.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }




    /* ---------------- SINGLE SEAT HOLD ---------------- */
    /**
     * Holds a single seat with gender-based rules:
     * - FEMALE: 10 minutes hold + blocks adjacent seats, requires confirmation
     * - MALE: 5 minutes hold, no adjacent blocking
     */
  @Transactional
public Map<String, Object> holdSeat(
        Long tripId,
        String seatNumber,
        Long userId,
        String gender
) {

    /* ------------------ Validation ------------------ */
    if (tripId == null || seatNumber == null || seatNumber.isBlank() || userId == null) {
        return Map.of("success", false, "message", "Invalid input parameters");
    }

    if (gender == null || gender.isBlank()) {
        gender = "N";
    }

    LocalDateTime now = LocalDateTime.now();
    boolean isFemale = "F".equalsIgnoreCase(gender);

    /* ------------------ Lock seat ------------------ */
    TripSeat seat = tripSeatRepository
            .findByTripIdAndSeatNumberForUpdate(tripId, seatNumber)
            .orElseThrow(() ->
                    new NoSuchElementException(
                            "Seat not found for tripId: " + tripId + ", seatNumber: " + seatNumber
                    )
            );

    /* 🚫 Already booked */
    if (seat.getStatus() == SeatStatus.BOOKED) {
        return Map.of("success", false, "message", "Seat already booked");
    }

    /* 🔐 Gender restriction check */
    genderValidator.validate(seat, gender);

    /* 🔒 Already held by another user */
    if (seat.getStatus() == SeatStatus.HELD
            && seat.getHoldExpiry() != null
            && seat.getHoldExpiry().isAfter(now)
            && !Objects.equals(seat.getHoldUserId(), userId)) {

        long remain = Duration.between(now, seat.getHoldExpiry()).toMinutes();
        return Map.of(
                "success", false,
                "message", "Seat already held. Remaining " + remain + " min"
        );
    }

    /* ------------------ Hold logic ------------------ */
    int holdMinutes = isFemale ? 10 : 5;
    seat.markAsHeld(userId, holdMinutes);
    tripSeatRepository.save(seat);

    /* ------------------ FEMALE ADJACENT BLOCKING ------------------ */
    List<String> blockedSeats = new ArrayList<>();

    if (isFemale) {
        List<String> nearbySeatNumbers = getNearbySeats(tripId, seatNumber);

        if (!nearbySeatNumbers.isEmpty()) {
            List<TripSeat> nearbySeats =
                    tripSeatRepository.findNearbySeats(tripId, nearbySeatNumbers);

            for (TripSeat nearby : nearbySeats) {
                if (nearby.getStatus() == SeatStatus.AVAILABLE) {
                    nearby.markAsGenderHeld("F", userId, holdMinutes);
                    blockedSeats.add(nearby.getSeatNumber());
                }
            }
            tripSeatRepository.saveAll(nearbySeats);
        }
    }

    /* ------------------ Trip & Bus Info ------------------ */
    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new NoSuchElementException("Trip not found"));

    Bus bus = trip.getBus();

    /* ------------------ Response ------------------ */
    Map<String, Object> response = new HashMap<>();
    response.put("success", true);
    response.put("seatDetails", Map.of(
            "seatId", seat.getId(),
            "seatNumber", seat.getSeatNumber(),
            "status", seat.getStatus().name(),
            "holdExpiry", seat.getHoldExpiry()
    ));
    response.put("tripDetails", Map.of(
            "tripId", trip.getId(),
            "from", trip.getSource(),
            "to", trip.getDestination()
    ));
    response.put("busDetails", Map.of(
            "busId", bus.getId(),
            "busName", bus.getBusName()
    ));

    if (isFemale) {
        response.put("nearbySeatsBlocked", blockedSeats);
        response.put("requiresConfirmation", true);
        response.put("holdDurationMinutes", 10);
    } else {
        response.put("requiresConfirmation", false);
        response.put("holdDurationMinutes", 5);
    }

    return response;
}


    /* ---------------- MULTIPLE SEAT HOLD ---------------- */
    /**
     * Holds multiple seats - ALL genders get 5 minutes hold, NO nearby gender blocking
     * This differs from single seat hold where FEMALE gets special treatment
     */
   @Transactional
public Map<String, Object> holdMultipleSeats(
        Long tripId,
        List<String> seatNumbers,
        Long userId,
        String gender
) {

    if (tripId == null || seatNumbers == null || seatNumbers.isEmpty() || userId == null) {
        return Map.of("success", false, "message", "Invalid input parameters");
    }

    LocalDateTime now = LocalDateTime.now();
    int holdMinutes = 5; // fixed for multi-seat hold

    /* Lock seats */
    List<TripSeat> seats =
            tripSeatRepository.findByTripIdAndSeatNumberInForUpdate(tripId, seatNumbers);

    Map<String, TripSeat> seatMap = seats.stream()
            .collect(Collectors.toMap(TripSeat::getSeatNumber, s -> s));

    List<Map<String, Object>> heldSeatsList = new ArrayList<>();
    List<TripSeat> seatsToSave = new ArrayList<>();

    for (String seatNum : seatNumbers) {
        TripSeat seat = seatMap.get(seatNum);

        if (seat == null) {
            heldSeatsList.add(Map.of(
                    "seatNumber", seatNum,
                    "success", false,
                    "message", "Seat not found"
            ));
            continue;
        }

        if (seat.getStatus() == SeatStatus.BOOKED) {
            heldSeatsList.add(Map.of(
                    "seatNumber", seatNum,
                    "success", false,
                    "message", "Seat already booked"
            ));
            continue;
        }

        if (seat.getStatus() == SeatStatus.HELD
                && seat.getHoldExpiry() != null
                && seat.getHoldExpiry().isAfter(now)
                && !Objects.equals(seat.getHoldUserId(), userId)) {

            long remain = Duration.between(now, seat.getHoldExpiry()).toMinutes();
            heldSeatsList.add(Map.of(
                    "seatNumber", seatNum,
                    "success", false,
                    "message", "Seat already held. Remaining " + remain + " min"
            ));
            continue;
        }

        seat.markAsHeld(userId, holdMinutes);
        seatsToSave.add(seat);

        heldSeatsList.add(Map.of(
                "seatNumber", seatNum,
                "status", seat.getStatus().name(),
                "holdExpiry", seat.getHoldExpiry(),
                "success", true
        ));
    }

    tripSeatRepository.saveAll(seatsToSave);

    Trip trip = tripRepository.findById(tripId).orElseThrow();

    Map<String, Object> result = new HashMap<>();
    result.put("success", true);
    result.put("heldSeats", heldSeatsList);
    result.put("holdDurationMinutes", holdMinutes);
    result.put("tripDetails", Map.of(
            "tripId", trip.getId(),
            "from", trip.getSource(),
            "to", trip.getDestination()
    ));

    return result;
}

@Transactional
public Map<String, Object> holdMultipleSeats(
        Long tripId,
        List<String> seatNumbers,
        Long userId
) {
    return holdMultipleSeats(tripId, seatNumbers, userId, "N");
}


    /* ---------------- GROUP SEAT HOLD ---------------- */
    /**
     * Holds an entire seat group - 5 minutes duration, no gender blocking
     */
   @Transactional
public Map<String, Object> holdSeatGroup(
        Long tripId,
        String groupName,
        Long userId,
        int minutes
) {

    Map<String, Object> groupResponse = getGroupSeats(tripId, 1);
    Map<String, List<String>> groups =
            (Map<String, List<String>>) groupResponse.get("groups");

    if (groups == null || !groups.containsKey(groupName)) {
        return Map.of("success", false, "message", "Invalid group name");
    }

    List<String> seatsToHold = groups.get(groupName);

    Map<String, Object> holdResult =
            holdMultipleSeats(tripId, seatsToHold, userId, "N");

    Map<String, Object> response = new HashMap<>();
    response.put("success", true);
    response.put("groupName", groupName);
    response.put("seatsHeld", holdResult.get("heldSeats"));
    response.put("holdDurationMinutes", 5);
    response.put("holdExpiry",
            seatsToHold.isEmpty() ? null : LocalDateTime.now().plusMinutes(5));
    response.put("suggestedGroup", groupResponse.get("bestGroup"));

    return response;
}


    /* ---------------- SINGLE SEAT BOOK ---------------- */
    /**
     * Books a seat - can only book if SAME USER held it AND hold is NOT expired
     * Validation uses DATABASE fields, not in-memory maps
     */@Transactional
public Map<String, Object> bookSeat(
        Long tripId,
        String seatNumber,
        Long userId,
        String gender
) {

    /* ------------------ Validation ------------------ */
    if (tripId == null || seatNumber == null || seatNumber.isBlank() || userId == null) {
        return Map.of("success", false, "message", "Invalid input parameters");
    }

    if (gender == null || gender.isBlank()) {
        gender = "N";
    }

    LocalDateTime now = LocalDateTime.now();

    /* ------------------ Lock seat ------------------ */
    TripSeat seat = tripSeatRepository
            .findByTripIdAndSeatNumberForUpdate(tripId, seatNumber)
            .orElseThrow(() -> new NoSuchElementException("Seat not found"));

    /* 🚫 Already booked */
    if (seat.getStatus() == SeatStatus.BOOKED) {
        return Map.of("success", false, "message", "Seat already booked");
    }

    /* 🔐 Gender restriction re-check (CRITICAL) */
    genderValidator.validate(seat, gender);

    /* ❌ Must be held */
    if (seat.getStatus() != SeatStatus.HELD) {
        return Map.of("success", false, "message", "You must hold the seat before booking");
    }

    /* ❌ Hold owner mismatch */
    if (!Objects.equals(seat.getHoldUserId(), userId)) {
        return Map.of("success", false, "message", "Seat held by another user");
    }

    /* ❌ Hold expired */
    if (seat.getHoldExpiry() == null || seat.getHoldExpiry().isBefore(now)) {
        seat.markAsAvailable();
        tripSeatRepository.save(seat);
        return Map.of("success", false, "message", "Hold expired. Please hold again");
    }

    /* ------------------ Fetch entities ------------------ */
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new NoSuchElementException("User not found"));

    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new NoSuchElementException("Trip not found"));

    /* ------------------ Create booking ------------------ */
    String bookingCode = RandomStringUtils.randomAlphanumeric(8).toUpperCase();

    Bookings booking = new Bookings();
    booking.setTrip(trip);
    booking.setTripSeat(seat);
    booking.setUser(user);
    booking.setSeatNumber(seatNumber);
    booking.setBookingCode(bookingCode);
    booking.setStatus("BOOKED");
    booking.setBookingTime(now);
    booking.setPassengerGender(gender);

    /* Snapshot */
    booking.setHoldUserIdSnapshot(seat.getHoldUserId());
    booking.setGenderHoldSnapshot(seat.getGenderHold());
    booking.setFromLocation(trip.getSource());
    booking.setToLocation(trip.getDestination());
    booking.setTravelDate(trip.getTravelDate());

    if (trip.getDepartureTime() != null && trip.getTravelDate() != null)
        booking.setDepartureTime(trip.getDepartureTime().atDate(trip.getTravelDate()));

    if (trip.getArrivalTime() != null && trip.getTravelDate() != null)
        booking.setArrivalTime(trip.getArrivalTime().atDate(trip.getTravelDate()));

    double price = pricingService.calculateDynamicPrice(tripId, seat, now);
    booking.setPrice(price);

    bookingRepository.save(booking);

    /* ------------------ Mark seat BOOKED ------------------ */
    seat.markAsBooked(gender, userId, trip.getTravelDate());
    tripSeatRepository.save(seat);

    /* ------------------ Update trip counts ------------------ */
    trip.decrementRemainingSeats(1);
    trip.setAvailableSeats(Math.max(0, trip.getAvailableSeats() - 1));
    tripRepository.save(trip);

    /* ------------------ Response ------------------ */
    return Map.of(
            "success", true,
            "seatNumber", seat.getSeatNumber(),
            "status", seat.getStatus().name(),
            "bookingCode", bookingCode,
            "bookingDate", now.toLocalDate(),
            "bookingTime", now.toLocalTime(),
            "price", price
    );
}



    /* ---------------- MULTIPLE SEAT BOOK ---------------- */
@Transactional
public Map<String, Object> bookMultipleSeats(
        Long tripId,
        List<String> seatNumbers,
        Long userId
) {

    if (tripId == null || seatNumbers == null || seatNumbers.isEmpty() || userId == null) {
        return Map.of("success", false, "message", "Invalid input parameters");
    }

    LocalDateTime now = LocalDateTime.now();
    String bookingCode = RandomStringUtils.randomAlphanumeric(8).toUpperCase();

    User user = userRepository.findById(userId)
            .orElseThrow(() -> new NoSuchElementException("User not found"));

    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new NoSuchElementException("Trip not found"));

    Bus bus = trip.getBus();

    List<TripSeat> seats =
            tripSeatRepository.findByTripIdAndSeatNumberInForUpdate(tripId, seatNumbers);

    Map<String, TripSeat> seatMap = seats.stream()
            .collect(Collectors.toMap(TripSeat::getSeatNumber, s -> s));

    List<Bookings> bookingsToSave = new ArrayList<>();
    List<TripSeat> seatsToSave = new ArrayList<>();
    List<Map<String, Object>> bookedSeats = new ArrayList<>();

    for (String seatNum : seatNumbers) {

        TripSeat seat = seatMap.get(seatNum);

        if (seat == null) {
            bookedSeats.add(Map.of("seatNumber", seatNum, "success", false, "message", "Seat not found"));
            continue;
        }

        if (seat.getStatus() == SeatStatus.BOOKED) {
            bookedSeats.add(Map.of("seatNumber", seatNum, "success", false, "message", "Seat already booked"));
            continue;
        }

        if (seat.getStatus() != SeatStatus.HELD) {
            bookedSeats.add(Map.of("seatNumber", seatNum, "success", false, "message", "You must hold the seat before booking"));
            continue;
        }

        if (!Objects.equals(seat.getHoldUserId(), userId)) {
            bookedSeats.add(Map.of("seatNumber", seatNum, "success", false, "message", "Seat held by another user"));
            continue;
        }

        if (seat.getHoldExpiry() == null || seat.getHoldExpiry().isBefore(now)) {
            seat.markAsAvailable();
            tripSeatRepository.save(seat);
            bookedSeats.add(Map.of("seatNumber", seatNum, "success", false, "message", "Hold expired"));
            continue;
        }

        /* Booking */
        Bookings booking = new Bookings();
        booking.setTrip(trip);
        booking.setTripSeat(seat);
        booking.setUser(user);
        booking.setSeatNumber(seatNum);
        booking.setBookingCode(bookingCode);
        booking.setStatus("BOOKED");
        booking.setBookingTime(now);
        booking.setPassengerGender(seat.getPassengerGender());
        booking.setTravelDate(trip.getTravelDate());
        booking.setHoldUserIdSnapshot(seat.getHoldUserId());
        booking.setGenderHoldSnapshot(seat.getGenderHold());
        booking.setFromLocation(trip.getSource());
        booking.setToLocation(trip.getDestination());

        if (trip.getTravelDate() != null && trip.getDepartureTime() != null)
            booking.setDepartureTime(trip.getDepartureTime().atDate(trip.getTravelDate()));

        if (trip.getTravelDate() != null && trip.getArrivalTime() != null)
            booking.setArrivalTime(trip.getArrivalTime().atDate(trip.getTravelDate()));

        booking.setPrice(pricingService.calculateDynamicPrice(tripId, seat, now));

        bookingsToSave.add(booking);

        String seatGender =
                seat.getPassengerGender() != null && !seat.getPassengerGender().isBlank()
                        ? seat.getPassengerGender()
                        : "N";

        seat.markAsBooked(seatGender, userId, trip.getTravelDate());
        seatsToSave.add(seat);

        bookedSeats.add(Map.of(
                "seatNumber", seatNum,
                "status", "BOOKED",
                "bookingCode", bookingCode,
                "price", booking.getPrice(),
                "success", true
        ));
    }

    bookingRepository.saveAll(bookingsToSave);
    tripSeatRepository.saveAll(seatsToSave);

    int successCount = seatsToSave.size();
    trip.decrementRemainingSeats(successCount);
    trip.setAvailableSeats(Math.max(0, trip.getAvailableSeats() - successCount));
    tripRepository.save(trip);

    Map<String, Object> response = new HashMap<>();
    response.put("success", true);
    response.put("bookingCode", bookingCode);
    response.put("bookedSeats", bookedSeats);
    response.put("tripDetails", Map.of(
            "tripId", trip.getId(),
            "from", trip.getSource(),
            "to", trip.getDestination(),
            "remainingSeats", trip.getRemainingSeats()
    ));
    response.put("busDetails", Map.of(
            "busId", bus.getId(),
            "busName", bus.getBusName(),
            "busType", bus.getBusType()
    ));

    return response;
}

    /* ---------------- GROUP BOOK ---------------- */
    /**
     * Books an entire seat group
     * User must have previously held all seats in the group
     */
    @Transactional
public Map<String, Object> bookSeatGroup(
        Long tripId,
        String groupName,
        Long userId
) {

    Map<String, Object> groupResponse = getGroupSeats(tripId, 1);
    Map<String, List<String>> groups =
            (Map<String, List<String>>) groupResponse.get("groups");

    if (groups == null || !groups.containsKey(groupName)) {
        return Map.of("success", false, "message", "Invalid group name");
    }

    List<String> seatsToBook = groups.get(groupName);

    Map<String, Object> response =
            bookMultipleSeats(tripId, seatsToBook, userId);

    Trip trip = tripRepository.findById(tripId).orElseThrow();

    if (response.containsKey("tripDetails")) {
        ((Map<String, Object>) response.get("tripDetails"))
                .put("remainingSeats", trip.getRemainingSeats());
    }

    return response;
}

    /* ---------------- CANCEL ---------------- */
    /**
     * Cancels booking(s) by booking code
     * Supports canceling all seats or selected seats
     * Updates trip seat counts correctly
     */
   @Transactional
public Map<String, Object> cancelSeatsByBookingCode(
        String bookingCode,
        List<String> seatNumbers
) {

    if (bookingCode == null || bookingCode.isBlank()) {
        return Map.of("success", false, "message", "Invalid booking code");
    }

    List<Bookings> bookings = bookingRepository.findAllByBookingCode(bookingCode);
    if (bookings.isEmpty()) {
        return Map.of("success", false, "message", "Invalid booking code: " + bookingCode);
    }

    List<Map<String, Object>> cancelledSeats = new ArrayList<>();
    Trip trip = null;
    int cancelledCount = 0;

    boolean isPartialCancel = seatNumbers != null && !seatNumbers.isEmpty();

    for (Bookings booking : bookings) {

        // If partial cancel, skip seats not selected
        if (isPartialCancel && !seatNumbers.contains(booking.getSeatNumber())) {
            continue;
        }

        // Already cancelled
        if (!"BOOKED".equalsIgnoreCase(booking.getStatus())) {
            cancelledSeats.add(Map.of(
                    "seatNumber", booking.getSeatNumber(),
                    "success", false,
                    "message", "Already cancelled"
            ));
            continue;
        }

        // Cancel booking (USE ENTITY METHOD)
        booking.markAsCancelled();

        // Release seat (USE RELATION)
        TripSeat seat = booking.getTripSeat();
        seat.markAsAvailable();

        bookingRepository.save(booking);
        tripSeatRepository.save(seat);

        trip = booking.getTrip();
        cancelledCount++;

        cancelledSeats.add(Map.of(
                "seatNumber", booking.getSeatNumber(),
                "status", "CANCELLED",
                "success", true
        ));
    }

    // ❗ Important: no seats matched in partial cancel
    if (isPartialCancel && cancelledCount == 0) {
        return Map.of(
                "success", false,
                "message", "No valid seats selected for cancellation",
                "availableSeats", bookings.stream()
                        .filter(b -> "BOOKED".equalsIgnoreCase(b.getStatus()))
                        .map(Bookings::getSeatNumber)
                        .toList()
        );
    }

    // Update trip availability
    if (trip != null && cancelledCount > 0) {
        trip.setAvailableSeats(trip.getAvailableSeats() + cancelledCount);
        tripRepository.save(trip);
    }

    return Map.of(
            "success", true,
            "bookingCode", bookingCode,
            "cancelledCount", cancelledCount,
            "cancelledSeats", cancelledSeats
    );
}


    /* ---------------- ADMIN RELEASE ---------------- */
    /**
     * Admin function to release a seat manually
     */
    // @Transactional
    // public Map<String, Object> releaseSeat(Long seatId) {
    //     if (seatId == null) {
    //         return Map.of("success", false, "message", "Invalid seatId");
    //     }
    //     TripSeat seat = tripSeatRepository
    //             .findById(seatId)
    //             .orElseThrow(() -> new NoSuchElementException("Seat not found with id: " + seatId));
        
    //     // Only update trip counts if seat was actually booked (not just held)
    //     boolean wasBooked = seat.getStatus() == SeatStatus.BOOKED;
        
    //     seat.markAsAvailable();
    //     tripSeatRepository.save(seat);

    //     // Update trip counts only if seat was booked
    //     if (wasBooked) {
    //         Trip trip = seat.getTrip();
    //         trip.setAvailableSeats(trip.getAvailableSeats() + 1);
    //         tripRepository.save(trip);
    //     }

    //     // Note: markAsAvailable() already clears hold fields

    //     return Map.of("seatNumber", seat.getSeatNumber(), "status", "AVAILABLE");
    // }


@Transactional
public Map<String, Object> releaseSeat(Long seatId) {

    if (seatId == null) {
        return Map.of("success", false, "message", "Invalid seatId");
    }

    TripSeat seat = tripSeatRepository
            .findById(seatId)
            .orElseThrow(() ->
                    new NoSuchElementException("Seat not found with id: " + seatId)
            );

    // -------- SAFETY CHECK --------
    if (seat.getStatus() == SeatStatus.AVAILABLE) {
        return Map.of(
                "success", false,
                "message", "Seat is already available"
        );
    }

    boolean wasBooked = seat.getStatus() == SeatStatus.BOOKED;

    // -------- RESET SEAT (UNCHANGED) --------
    seat.markAsAvailable();
    tripSeatRepository.save(seat);

    // -------- UPDATE TRIP COUNTS (FIXED) --------
    if (wasBooked && seat.getTrip() != null) {
        Trip trip = seat.getTrip();

        trip.setAvailableSeats(trip.getAvailableSeats() + 1);
        trip.setRemainingSeats(trip.getRemainingSeats() + 1);

        tripRepository.save(trip);
    }

    return Map.of(
            "success", true,
            "seatNumber", seat.getSeatNumber(),
            "status", "AVAILABLE"
    );
}




    /* ---------------- CHECK AVAILABILITY ---------------- */
    public boolean isSeatAvailable(Long tripId, String seatNumber) {
        if (tripId == null || seatNumber == null || seatNumber.isBlank()) {
            return false;
        }

        TripSeat seat = tripSeatRepository
                .findByTrip_IdAndSeatNumber(tripId, seatNumber)
                .orElseThrow(() -> new NoSuchElementException("Seat not found for tripId: " + tripId + ", seatNumber: " + seatNumber));

        // If seat is held and not expired → NOT available
        if (seat.getStatus() == SeatStatus.HELD
                && seat.getHoldExpiry() != null
                && seat.getHoldExpiry().isAfter(LocalDateTime.now())) {
            return false;
        }

        // Available only if status is AVAILABLE
        return seat.getStatus() == SeatStatus.AVAILABLE;
    }


    /* ---------------- NEARBY GENDER ---------------- */
    public List<Map<String, String>> getNearbySeatsGender(Long tripId, String seatNumber) {
        List<String> nearbySeatNumbers = getNearbySeats(tripId, seatNumber);
        List<TripSeat> nearbySeats = tripSeatRepository
                .findNearbySeats(tripId, nearbySeatNumbers);
        List<Map<String, String>> result = new ArrayList<>();
        for (TripSeat s : nearbySeats) {
            result.add(Map.of("seatNumber", s.getSeatNumber(), "gender", s.getPassengerGender() != null ? s.getPassengerGender() : "NONE"));
        }
        return result;
    }


    /* ---------------- BEST GROUP SUGGESTION ---------------- */
    /**
     * Suggests the best available group based on consecutive seats and availability
     */
    @Transactional(readOnly = true)
    public Map<String, Object> suggestBestGroup(Long tripId, int passengerCount) {
        if (passengerCount <= 0) {
            return Map.of("success", false, "message", "Invalid passenger count");
        }

        // Get available seats
        List<TripSeat> seats = getAvailableSeatsByTripInternal(tripId);

        // Sort by row and prefer window seats (A, C typically)
        seats.sort(Comparator.comparing(TripSeat::getSeatRow)
                .thenComparing(s -> s.getSeatNumber().endsWith("A") || s.getSeatNumber().endsWith("C") ? 0 : 1));

        // Find consecutive groups
        List<List<TripSeat>> groups = new ArrayList<>();
        for (int i = 0; i <= seats.size() - passengerCount; i++) {
            List<TripSeat> group = seats.subList(i, i + passengerCount);
            groups.add(new ArrayList<>(group)); // Create new list to avoid subList issues
        }

        if (groups.isEmpty()) {
            return Map.of("success", false, "message", "No suitable group found");
        }

        // Return best group (first consecutive group found)
        List<TripSeat> bestGroup = groups.get(0);
        List<String> seatNumbers = bestGroup.stream()
                .map(TripSeat::getSeatNumber)
                .collect(Collectors.toList());

        return Map.of(
                "success", true,
                "groupSeatNumbers", seatNumbers,
                "seatDetails", bestGroup.stream().map(this::mapToDTO).collect(Collectors.toList())
        );
    }



    /* ---------------- CHANGE GROUP ---------------- */
    @Transactional
    public Map<String, Object> changeGroupSeats(String bookingCode, String newGroupId) {
        List<Bookings> bookings = bookingRepository.findAllByBookingCode(bookingCode);
        if (bookings.isEmpty()) return Map.of("success", false, "message", "Invalid booking code");

        Trip trip = bookings.get(0).getTrip();
        Long userId = bookings.get(0).getUser().getId();

        cancelSeatsByBookingCode(bookingCode, null);

        Map<String, Object> groupResponse = getGroupSeats(trip.getId(), bookings.size());
        Map<String, List<String>> groups = (Map<String, List<String>>) groupResponse.get("groups");
        if (groups == null || !groups.containsKey(newGroupId))
            return Map.of("success", false, "message", "Invalid new group ID");

        List<String> newSeats = groups.get(newGroupId);
        holdMultipleSeats(trip.getId(), newSeats, userId);
        return bookMultipleSeats(trip.getId(), newSeats, userId);
    }

    /* ---------------- HELPER METHODS ---------------- */

    /**
     * Helper method to release expired holds (used by scheduled cleanup)
     * Note: This method is primarily used by the scheduled cleanup task.
     * Individual seat cleanup happens through markAsAvailable() which calls clearHold()
     */
    private void cleanupExpiredHold(Long seatId) {
        tripSeatRepository.findById(seatId).ifPresent(seat -> {
            // Only release if seat is HELD and expired, not already booked
            if (seat.getStatus() == SeatStatus.HELD 
                    && seat.getHoldExpiry() != null 
                    && seat.getHoldExpiry().isBefore(LocalDateTime.now())) {
                seat.markAsAvailable();
                tripSeatRepository.save(seat);
            }
        });
    }



    /**
     * Get nearby seat numbers for gender-based blocking
     */
    private List<String> getNearbySeats(Long tripId, String seatNumber) {
        List<TripSeat> seats = getSeatsByTripInternal(tripId).stream()
                .sorted(Comparator.comparing(this::seatSortKey))
                .collect(Collectors.toList());

        int index = -1;
        for (int i = 0; i < seats.size(); i++)
            if (seats.get(i).getSeatNumber().equals(seatNumber)) index = i;

        List<String> nearby = new ArrayList<>();
        if (index > 0) nearby.add(seats.get(index - 1).getSeatNumber());
        if (index < seats.size() - 1) nearby.add(seats.get(index + 1).getSeatNumber());
        return nearby;
    }

    /**
     * Helper to sort seat numbers numerically
     */
    private int seatSortKey(TripSeat seat) {
        String numberPart = seat.getSeatNumber().replaceAll("[^0-9]", "");
        return numberPart.isEmpty() ? 0 : Integer.parseInt(numberPart);
    }

    /* ---------------- DYNAMIC PRICING ---------------- */

    /* ---------------- GROUP SEAT SEARCH ---------------- */
    /**
     * Gets available seat groups for a trip
     * Returns groups with consecutive seat numbers
     * Response includes group name, seat numbers, and seat details
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getGroupSeats(Long tripId, int passengerCount) {
        if (passengerCount <= 0) {
            return Map.of("success", false, "message", "Invalid passenger count");
        }

        // Get available seats
        List<TripSeat> availableSeats = tripSeatRepository
                .findByTrip_IdAndStatus(tripId, SeatStatus.AVAILABLE);

        // Sort seats by seat number
        availableSeats.sort(Comparator.comparing(this::seatSortKey));

        // Find consecutive groups
        List<List<TripSeat>> possibleGroups = new ArrayList<>();
        List<TripSeat> currentGroup = new ArrayList<>();

        for (TripSeat seat : availableSeats) {
            if (currentGroup.isEmpty()) {
                currentGroup.add(seat);
            } else {
                String prevSeat = currentGroup.get(currentGroup.size() - 1).getSeatNumber();

                try {
                    // Extract numeric part to check consecutiveness
                    int prevNum = Integer.parseInt(prevSeat.replaceAll("[^0-9]", ""));
                    int currentNum = Integer.parseInt(seat.getSeatNumber().replaceAll("[^0-9]", ""));

                    // If consecutive, add to current group
                    if (currentNum == prevNum + 1) {
                        currentGroup.add(seat);
                    } else {
                        // Not consecutive, start new group
                        currentGroup.clear();
                        currentGroup.add(seat);
                    }
                } catch (NumberFormatException e) {
                    // If can't parse numbers, start new group
                    currentGroup.clear();
                    currentGroup.add(seat);
                }
            }

            // If we have enough seats for a group, save it
            if (currentGroup.size() == passengerCount) {
                possibleGroups.add(new ArrayList<>(currentGroup));
                currentGroup.remove(0); // sliding window approach
            }
        }

        if (possibleGroups.isEmpty()) {
            return Map.of(
                    "success", false,
                    "message", "No consecutive group seats available"
            );
        }

        // Build groups map with names G1, G2, etc.
        Map<String, List<String>> groupsMap = new LinkedHashMap<>();
        Map<String, List<TripSeatResponseDTO>> groupsWithDetails = new LinkedHashMap<>();
        int index = 1;

        for (List<TripSeat> group : possibleGroups) {
            String groupName = "G" + index++;
            groupsMap.put(groupName, group.stream().map(TripSeat::getSeatNumber).collect(Collectors.toList()));
            groupsWithDetails.put(groupName, group.stream().map(this::mapToDTO).collect(Collectors.toList()));
        }

        List<TripSeat> bestGroup = possibleGroups.get(0);

        return Map.of(
                "success", true,
                "requestedCount", passengerCount,
                "totalGroupsFound", groupsMap.size(),
                "groups", groupsMap,
                "groupsWithDetails", groupsWithDetails,
                "bestGroup", bestGroup.stream()
                        .map(TripSeat::getSeatNumber)
                        .collect(Collectors.toList()),
                "bestGroupDetails", bestGroup.stream()
                        .map(this::mapToDTO)
                        .collect(Collectors.toList())
        );
    }


    /* ---------------- SEAT SUGGESTION ---------------- */
    public Map<String, Object> suggestBestAvailableSeats(Long tripId, int count) {
        List<String> seats = getAvailableSeatsByTripInternal(tripId).stream()
                .sorted(Comparator.comparing(this::seatSortKey))
                .limit(count)
                .map(TripSeat::getSeatNumber)
                .toList();
        return Map.of("suggestedSeats", seats);
    }

    public Map<String, Object> suggestSeatsBasedOnHistory(Long userId, int count) {
        List<String> pastSeats = bookingRepository.findSeatsByUserId(userId).stream()
                .limit(count)
                .toList();
        return Map.of("suggestedSeats", pastSeats);
    }

    /* ---------------- NEW HELPER METHODS FOR HOLD FEATURE ---------------- */

    /**
     * Save seat snapshot to booking when a seat is converted from HOLD to BOOKED
     */
    // private void saveBookingSnapshot(TripSeat seat, Trip trip, Long userId, String passengerGender) {
    //     Bookings booking = new Bookings();
    //     booking.setTrip(trip);
    //     booking.getTripSeat().getTrip().getBus();

    //     // set the User entity
    //     User user = userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("User not found"));
    //     booking.setUser(user);

    //     booking.setSeatNumber(seat.getSeatNumber());
    //     booking.setBookingCode(RandomStringUtils.randomAlphanumeric(8).toUpperCase());
    //     booking.setStatus("BOOKED");

    //     // Snapshot data
    //     booking.setUser(user);
    //     booking.setPassengerGender(passengerGender);
    //     booking.setTravelDate(trip.getTravelDate());
    //     booking.setHoldUserIdSnapshot(seat.getHoldUserId());
    //     booking.setGenderHoldSnapshot(seat.getGenderHold());
    //     booking.setFromLocation(trip.getSource());
    //     booking.setToLocation(trip.getDestination());
    //     // departure/arrival as LocalDateTime (trip.getTravelDate + LocalTime)
    //     if (trip.getTravelDate() != null && trip.getDepartureTime() != null) {
    //         booking.setDepartureTime(trip.getDepartureTime().atDate(trip.getTravelDate()));
    //     }
    //     if (trip.getTravelDate() != null && trip.getArrivalTime() != null) {
    //         booking.setArrivalTime(trip.getArrivalTime().atDate(trip.getTravelDate()));
    //     }

    //     // Use pricingService instead of direct calculateDynamicPrice call
    //     double price = pricingService.calculateDynamicPrice(trip.getId(), seat, LocalDateTime.now());
    //     booking.setPrice(price);

    //     bookingRepository.save(booking);
    // }



    private void saveBookingSnapshot(
        TripSeat seat,
        Trip trip,
        Long userId,
        String passengerGender
) {

    // -------- VALIDATION (SAFE ADDITION) --------
    if (seat == null || trip == null || userId == null) {
        throw new IllegalArgumentException("Invalid booking snapshot data");
    }

    Bookings booking = new Bookings();

    // -------- CORE RELATIONS (MISSING BEFORE) --------
    booking.setTrip(trip);
    booking.setTripSeat(seat);

    User user = userRepository.findById(userId)
            .orElseThrow(() -> new NoSuchElementException("User not found"));
    booking.setUser(user);

    // -------- BOOKING IDENTITY --------
    booking.setSeatNumber(seat.getSeatNumber());
    booking.setBookingCode(RandomStringUtils.randomAlphanumeric(8).toUpperCase());
    booking.setStatus("BOOKED");
    booking.setBookingTime(LocalDateTime.now()); // ✅ FIX

    // -------- SNAPSHOT DATA (UNCHANGED LOGIC) --------
    booking.setPassengerGender(
            passengerGender != null && !passengerGender.isBlank()
                    ? passengerGender
                    : "N"
    );

    booking.setTravelDate(trip.getTravelDate());
    booking.setHoldUserIdSnapshot(seat.getHoldUserId());
    booking.setGenderHoldSnapshot(seat.getGenderHold());

    booking.setFromLocation(trip.getSource());
    booking.setToLocation(trip.getDestination());

    // -------- DEPARTURE / ARRIVAL SNAPSHOT --------
    if (trip.getTravelDate() != null && trip.getDepartureTime() != null) {
        booking.setDepartureTime(
                trip.getDepartureTime().atDate(trip.getTravelDate())
        );
    }

    if (trip.getTravelDate() != null && trip.getArrivalTime() != null) {
        booking.setArrivalTime(
                trip.getArrivalTime().atDate(trip.getTravelDate())
        );
    }

    // -------- PRICING (UNCHANGED) --------
    double price = pricingService.calculateDynamicPrice(
            trip.getId(),
            seat,
            LocalDateTime.now()
    );
    booking.setPrice(price);

    bookingRepository.save(booking);
}


    /**
     * Scheduled cleanup for expired gender-based holds
     */
    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void cleanupExpiredHolds() {

        LocalDateTime now = LocalDateTime.now();

        int releasedCount = tripSeatRepository.releaseExpiredHolds(
                SeatStatus.HELD,
                SeatStatus.AVAILABLE,
                now
        );

        // Clear entity manager cache to ensure fresh data on next queries
        entityManager.clear();
        
        // Note: No in-memory maps to clean up - all hold tracking is in database
        // The releaseExpiredHolds query above updates the database directly
    }

    


}
