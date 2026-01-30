package mini.projectt.BusReservation.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.adminDTO.TripDTO;
import mini.projectt.BusReservation.dto.adminDTO.TripSeatResponseDTO;
import mini.projectt.BusReservation.enums.SeatStatus;
import mini.projectt.BusReservation.enums.TripType;
// import mini.projectt.BusReservation.model.*;
import mini.projectt.BusReservation.repository.*;
import mini.projectt.BusReservation.repository.ownerRepository.TripInstanceRepository;
import mini.projectt.BusReservation.service.ownerService.TripInstanceService;
import mini.projectt.BusReservation.service.payment.MockRefundService;
import mini.projectt.BusReservation.service.pricing.PricingService;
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
import mini.projectt.BusReservation.model.payment.Refund;
import mini.projectt.BusReservation.model.seat.SeatChangeHistory;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripInstance;
import mini.projectt.BusReservation.model.trip.TripSeat;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SeatService {
private BusSeatRepository busSeatRepository;
    @Autowired
    private   TripSeatRepository tripSeatRepository;

@Autowired
private MockRefundService mockRefundService;


    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final TripInstanceService tripInstanceService;
    private final TripInstanceRepository tripInstanceRepository;

    @Autowired
private GenderRestrictionValidator genderValidator;

    @Autowired
    private PricingService pricingService;
    @Autowired
    private SeatChangeHistoryRepository seatChangeHistoryRepository;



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


public TripSeat getSeatForUpdate(
            TripInstance instance,
            String seatNumber
    ) {
        return tripSeatRepository
                .findByTripInstanceAndSeatNumberForUpdate(
                        instance.getId(),
                        seatNumber
                )
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Seat not found: " + seatNumber
                        )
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
public Map<String, Object> holdSeat(
            Long tripId,
            LocalDate travelDate,
            String seatNumber,
            Long userId,
            String gender
    ) {

        if (tripId == null || travelDate == null ||
                seatNumber == null || seatNumber.isBlank() || userId == null) {
            return Map.of("success", false, "message", "Invalid input parameters");
        }

        if (gender == null || gender.isBlank()) gender = "N";

        boolean isFemale = "F".equalsIgnoreCase(gender);
        LocalDateTime now = LocalDateTime.now();

        /* -------- Trip & Instance -------- */
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new NoSuchElementException("Trip not found"));

        TripInstance instance =
                tripInstanceService.getOrCreateInstance(trip, travelDate);

        /* -------- Lock seat -------- */
        TripSeat seat = tripSeatRepository
                .findByTripInstanceAndSeatNumberForUpdate(
                        instance.getId(), seatNumber
                )
                .orElseThrow(() ->
                        new NoSuchElementException("Seat not found: " + seatNumber)
                );

        if (seat.getStatus() == SeatStatus.BOOKED) {
            return Map.of("success", false, "message", "Seat already booked");
        }

        genderValidator.validate(seat, gender);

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

        int holdMinutes = isFemale ? 10 : 5;
        seat.markAsHeld(userId, holdMinutes);

        /* -------- Female adjacency -------- */
        List<String> blockedSeats = new ArrayList<>();

        if (isFemale) {

    List<String> nearbySeatNumbers =
            getNearbySeats(instance, seatNumber);

    if (!nearbySeatNumbers.isEmpty()) {

        List<TripSeat> nearbySeats =
                tripSeatRepository.findNearbySeatsForUpdate(
                        instance.getId(),
                        nearbySeatNumbers
                );

        for (TripSeat nearby : nearbySeats) {
            if (nearby.getStatus() == SeatStatus.AVAILABLE) {
                nearby.markAsGenderHeld("F", userId, holdMinutes);
                blockedSeats.add(nearby.getSeatNumber());
            }
        }

        tripSeatRepository.saveAll(nearbySeats);
    }
}

        tripSeatRepository.save(seat);

        /* -------- Response -------- */
        Bus bus = trip.getBus();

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
                "to", trip.getDestination(),
                "travelDate", travelDate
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
        LocalDate travelDate,          // ✅ REQUIRED
        List<String> seatNumbers,
        Long userId,
        String gender
) {

    /* ------------------ Validation ------------------ */
    if (tripId == null || travelDate == null ||
            seatNumbers == null || seatNumbers.isEmpty() || userId == null) {

        return Map.of("success", false, "message", "Invalid input parameters");
    }

    if (gender == null || gender.isBlank()) {
        gender = "N";
    }

    LocalDateTime now = LocalDateTime.now();
    int holdMinutes = 5; // fixed for multi-seat hold

    /* ------------------ Trip & TripInstance ------------------ */
    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new NoSuchElementException("Trip not found"));

    TripInstance tripInstance =
            tripInstanceService.getOrCreateInstance(trip, travelDate);

    /* ------------------ Lock seats (PESSIMISTIC) ------------------ */
    List<TripSeat> seats =
            tripSeatRepository.findByTripInstanceAndSeatNumberInForUpdate(
                    tripInstance.getId(), seatNumbers
            );

    Map<String, TripSeat> seatMap = seats.stream()
            .collect(Collectors.toMap(TripSeat::getSeatNumber, s -> s));

    List<Map<String, Object>> heldSeatsList = new ArrayList<>();
    List<TripSeat> seatsToSave = new ArrayList<>();

    /* ------------------ Hold logic ------------------ */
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

    /* ------------------ Save ------------------ */
    tripSeatRepository.saveAll(seatsToSave);

    /* ------------------ Response ------------------ */
    Map<String, Object> result = new HashMap<>();
    result.put("success", true);
    result.put("heldSeats", heldSeatsList);
    result.put("holdDurationMinutes", holdMinutes);

    result.put("tripDetails", Map.of(
            "tripId", trip.getId(),
            "from", trip.getSource(),
            "to", trip.getDestination(),
            "travelDate", travelDate
    ));

    return result;
}



@Transactional
public Map<String, Object> holdMultipleSeats(
        Long tripId,
        LocalDate travelDate,
        List<String> seatNumbers,
        Long userId
) {
    return holdMultipleSeats(tripId, travelDate, seatNumbers, userId, "N");
}



    /* ---------------- GROUP SEAT HOLD ---------------- */
    /**
     * Holds an entire seat group - 5 minutes duration, no gender blocking
     */
 @Transactional
public Map<String, Object> holdSeatGroup(
        Long tripId,
        LocalDate travelDate,        // ✅ REQUIRED
        String groupName,
        Long userId,
        int minutes
) {

    if (tripId == null || travelDate == null ||
        groupName == null || groupName.isBlank() || userId == null) {

        return Map.of("success", false, "message", "Invalid input parameters");
    }

    /* ---------- Resolve group seats (INSTANCE BASED) ---------- */
    Map<String, Object> groupResponse =
            getGroupSeats(tripId, travelDate, 1);   // ✅ FIXED

    @SuppressWarnings("unchecked")
    Map<String, List<String>> groups =
            (Map<String, List<String>>) groupResponse.get("groups");

    if (groups == null || !groups.containsKey(groupName)) {
        return Map.of("success", false, "message", "Invalid group name");
    }

    List<String> seatsToHold = groups.get(groupName);

    if (seatsToHold.isEmpty()) {
        return Map.of("success", false, "message", "No seats found for group");
    }

    /* ---------- Hold seats (date-aware) ---------- */
    Map<String, Object> holdResult =
            holdMultipleSeats(
                    tripId,
                    travelDate,
                    seatsToHold,
                    userId,
                    "N"
            );

    /* ---------- Response ---------- */
    int holdMinutes = minutes > 0 ? minutes : 5;

    return Map.of(
            "success", true,
            "groupName", groupName,
            "seatsHeld", holdResult.get("heldSeats"),
            "holdDurationMinutes", holdMinutes,
            "holdExpiry", LocalDateTime.now().plusMinutes(holdMinutes),
            "suggestedGroup", groupResponse.get("bestGroup"),
            "tripDetails", Map.of(
                    "tripId", tripId,
                    "travelDate", travelDate
            )
    );
}

    /* ---------------- SINGLE SEAT BOOK ---------------- */
    /**
     * Books a seat - can only book if SAME USER held it AND hold is NOT expired
     * Validation uses DATABASE fields, not in-memory maps
     */
    
@Transactional
public Map<String, Object> bookSeat(
        Long tripId,
        LocalDate travelDate,   // ✅ REQUIRED
        String seatNumber,
        Long userId,
        String gender
) {

    /* ------------------ Validation ------------------ */
    if (tripId == null || travelDate == null ||
        seatNumber == null || seatNumber.isBlank() || userId == null) {

        return Map.of("success", false, "message", "Invalid input parameters");
    }

    if (gender == null || gender.isBlank()) gender = "N";

    LocalDateTime now = LocalDateTime.now();

    /* ------------------ Trip & Instance ------------------ */
    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new NoSuchElementException("Trip not found"));

    TripInstance instance =
            tripInstanceService.getOrCreateInstance(trip, travelDate);

    /* ------------------ Lock seat ------------------ */
    TripSeat seat = tripSeatRepository
            .findByTripInstanceAndSeatNumberForUpdate(
                    instance.getId(), seatNumber
            )
            .orElseThrow(() -> new NoSuchElementException("Seat not found"));

    /* 🚫 Already booked */
    if (seat.getStatus() == SeatStatus.BOOKED) {
        return Map.of("success", false, "message", "Seat already booked");
    }

    /* 🔐 Gender re-check */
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

    /* ------------------ Fetch user ------------------ */
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new NoSuchElementException("User not found"));

    /* ------------------ Create booking ------------------ */
    String bookingCode =
            RandomStringUtils.randomAlphanumeric(8).toUpperCase();

    Bookings booking = new Bookings();
    booking.setTrip(trip);
    booking.setTripInstance(instance);     // ✅ IMPORTANT
    booking.setTripSeat(seat);
    booking.setUser(user);
    booking.setSeatNumber(seatNumber);
    booking.setBookingCode(bookingCode);
    booking.setStatus("BOOKED");
    booking.setBookingTime(now);
    booking.setPassengerGender(gender);

    /* -------- Snapshots -------- */
    booking.setHoldUserIdSnapshot(seat.getHoldUserId());
    booking.setGenderHoldSnapshot(seat.getGenderHold());
    booking.setFromLocation(trip.getSource());
    booking.setToLocation(trip.getDestination());
    booking.setTravelDate(travelDate);

    if (trip.getDepartureTime() != null) {
        booking.setDepartureTime(trip.getDepartureTime().atDate(travelDate));
    }
    if (trip.getArrivalTime() != null) {
        booking.setArrivalTime(trip.getArrivalTime().atDate(travelDate));
    }

   double price = pricingService.calculateDynamicPrice(
        tripId,
        travelDate,
        seat,
        now
);


   
    booking.setPrice(price);

    bookingRepository.save(booking);

    /* ------------------ Mark seat BOOKED ------------------ */
    seat.markAsBooked(gender, userId, travelDate);
    tripSeatRepository.save(seat);

    /* ------------------ Update instance counts ------------------ */
    instance.setRemainingSeats(instance.getRemainingSeats() - 1);
    instance.setAvailableSeats(Math.max(0, instance.getAvailableSeats() - 1));
    tripInstanceRepository.save(instance);

    /* ------------------ Response ------------------ */
    return Map.of(
            "success", true,
            "seatNumber", seat.getSeatNumber(),
            "status", seat.getStatus().name(),
            "bookingCode", bookingCode,
            "bookingDate", now.toLocalDate(),
            "bookingTime", now.toLocalTime(),
            "travelDate", travelDate,
            "price", price
    );
}



    /* ---------------- MULTIPLE SEAT BOOK ---------------- */

    @Transactional
public Map<String, Object> bookMultipleSeats(
        Long tripId,
        LocalDate travelDate,              // ✅ REQUIRED
        List<String> seatNumbers,
        Long userId
) {

    if (tripId == null || travelDate == null ||
        seatNumbers == null || seatNumbers.isEmpty() || userId == null) {

        return Map.of("success", false, "message", "Invalid input parameters");
    }

    LocalDateTime now = LocalDateTime.now();

    /* -------- Trip & Instance -------- */
    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new NoSuchElementException("Trip not found"));

    TripInstance instance =
            tripInstanceService.getOrCreateInstance(trip, travelDate);

    User user = userRepository.findById(userId)
            .orElseThrow(() -> new NoSuchElementException("User not found"));

    List<Map<String, Object>> bookedSeats = new ArrayList<>();
    double totalPrice = 0;

    for (String seatNumber : seatNumbers) {

        /* -------- Lock seat -------- */
        TripSeat seat = tripSeatRepository
                .findByTripInstanceAndSeatNumberForUpdate(
                        instance.getId(), seatNumber
                )
                .orElseThrow(() ->
                        new NoSuchElementException("Seat not found: " + seatNumber)
                );

        if (seat.getStatus() != SeatStatus.HELD) {
            return Map.of("success", false,
                    "message", "Seat not held: " + seatNumber);
        }

        if (!Objects.equals(seat.getHoldUserId(), userId)) {
            return Map.of("success", false,
                    "message", "Seat held by another user: " + seatNumber);
        }

        if (seat.getHoldExpiry() == null || seat.getHoldExpiry().isBefore(now)) {
            seat.markAsAvailable();
            tripSeatRepository.save(seat);
            return Map.of("success", false,
                    "message", "Hold expired for seat: " + seatNumber);
        }

        /* -------- Create booking -------- */
        String bookingCode =
                RandomStringUtils.randomAlphanumeric(8).toUpperCase();

        Bookings booking = new Bookings();
        booking.setTrip(trip);
        booking.setTripInstance(instance);
        booking.setTripSeat(seat);
        booking.setUser(user);
        booking.setSeatNumber(seatNumber);
        booking.setBookingCode(bookingCode);
        booking.setStatus("BOOKED");
        booking.setBookingTime(now);
        booking.setPassengerGender(seat.getGenderHold());
        booking.setTravelDate(travelDate);

        if (trip.getDepartureTime() != null)
            booking.setDepartureTime(trip.getDepartureTime().atDate(travelDate));

        if (trip.getArrivalTime() != null)
            booking.setArrivalTime(trip.getArrivalTime().atDate(travelDate));

        double price = pricingService.calculateDynamicPrice(
        tripId,
        travelDate,
        seat,
        now
);


        booking.setPrice(price);

        bookingRepository.save(booking);

        /* -------- Mark seat booked -------- */
        seat.markAsBooked(seat.getGenderHold(), userId, travelDate);
        tripSeatRepository.save(seat);

        totalPrice += price;

        bookedSeats.add(Map.of(
                "seatNumber", seatNumber,
                "bookingCode", bookingCode,
                "price", price
        ));
    }

    /* -------- Update instance counts -------- */
    instance.setRemainingSeats(
            instance.getRemainingSeats() - seatNumbers.size()
    );
    instance.setAvailableSeats(
            Math.max(0, instance.getAvailableSeats() - seatNumbers.size())
    );
    tripInstanceRepository.save(instance);

    return Map.of(
            "success", true,
            "tripId", tripId,
            "travelDate", travelDate,
            "totalSeatsBooked", seatNumbers.size(),
            "totalPrice", totalPrice,
            "bookedSeats", bookedSeats
    );
}


    /* ---------------- GROUP BOOK ---------------- */
    /**
     * Books an entire seat group
     * User must have previously held all seats in the group
     */
   
@Transactional
public Map<String, Object> bookSeatGroup(
        Long tripId,
        LocalDate travelDate,     // ✅ REQUIRED
        String groupName,
        Long userId
) {

    if (tripId == null || travelDate == null ||
        groupName == null || groupName.isBlank() || userId == null) {

        return Map.of("success", false, "message", "Invalid input parameters");
    }

    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new NoSuchElementException("Trip not found"));

    TripInstance instance =
            tripInstanceService.getOrCreateInstance(trip, travelDate);

    /* ---------- Resolve group seats (INSTANCE BASED) ---------- */
    Map<String, Object> groupResponse =
            getGroupSeats(tripId, travelDate, 1);   // ✅ FIXED

    @SuppressWarnings("unchecked")
    Map<String, List<String>> groups =
            (Map<String, List<String>>) groupResponse.get("groups");

    if (groups == null || !groups.containsKey(groupName)) {
        return Map.of("success", false, "message", "Invalid group name");
    }

    List<String> seatsToBook = groups.get(groupName);

    if (seatsToBook.isEmpty()) {
        return Map.of("success", false, "message", "No seats in group");
    }

    /* ---------- Delegate booking ---------- */
    Map<String, Object> response =
            bookMultipleSeats(tripId, travelDate, seatsToBook, userId);

    /* ---------- Enrich response ---------- */
    response.put("groupName", groupName);
    response.put("travelDate", travelDate);
    response.put("remainingSeats", instance.getRemainingSeats());
    response.put("totalSeatsInGroup", seatsToBook.size());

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

    List<Bookings> bookings =
            bookingRepository.findAllByBookingCode(bookingCode);

    if (bookings.isEmpty()) {
        return Map.of("success", false, "message", "Booking not found");
    }

    boolean partialCancel =
            seatNumbers != null && !seatNumbers.isEmpty();

    List<Map<String, Object>> cancelledSeats = new ArrayList<>();
    double refundAmount = 0;
    int cancelledCount = 0;
    TripInstance instance = null;

    for (Bookings booking : bookings) {

        if (partialCancel &&
                !seatNumbers.contains(booking.getSeatNumber())) {
            continue;
        }

        if (!"BOOKED".equalsIgnoreCase(booking.getStatus())) {
            continue;
        }

        booking.markAsCancelled();

        TripSeat seat = booking.getTripSeat();
        seat.markAsAvailable();

        refundAmount += booking.getPrice();
        cancelledCount++;

        bookingRepository.save(booking);
        tripSeatRepository.save(seat);

        instance = booking.getTripInstance();

        cancelledSeats.add(Map.of(
                "seatNumber", booking.getSeatNumber(),
                "refund", booking.getPrice(),
                "status", "CANCELLED"
        ));
    }

    if (cancelledCount == 0) {
        return Map.of(
                "success", false,
                "message", "No valid seats selected for cancellation"
        );
    }

    // ✅ Update seat counts
    if (instance != null) {
        instance.setAvailableSeats(
                instance.getAvailableSeats() + cancelledCount
        );
        instance.setRemainingSeats(
                instance.getRemainingSeats() + cancelledCount
        );
        tripInstanceRepository.save(instance);
    }

    // 💰 MOCK REFUND
    Refund refund =
            mockRefundService.processRefund(
                    bookingCode,
                    refundAmount
            );

    return Map.of(
            "success", true,
            "bookingCode", bookingCode,
            "cancelledSeats", cancelledSeats,
            "cancelledCount", cancelledCount,
            "refundAmount", refundAmount,
            "refundTransactionId", refund.getRefundTransactionId(),
            "refundedAt", refund.getRefundedAt()
    );
}


// change seat


@Transactional
public Map<String, Object> changeSeat(
        String bookingCode,
        String oldSeatNumber,
        String newSeatNumber,
        Long userId
) {

    Bookings booking = bookingRepository
            .findByBookingCodeAndSeatNumber(bookingCode, oldSeatNumber)
            .orElseThrow(() ->
                    new NoSuchElementException("Booking not found"));

    if (!booking.getUser().getId().equals(userId)) {
        return Map.of("success", false, "message", "Unauthorized");
    }

    LocalDateTime now = LocalDateTime.now();

    if (booking.getDepartureTime().isBefore(now)) {
        return Map.of(
                "success", false,
                "message", "Cannot change seat after trip start"
        );
    }

    TripInstance instance = booking.getTripInstance();
    Trip trip = booking.getTrip();
    Bus bus = trip.getBus();

    // 🔐 Lock new seat
    TripSeat newSeat = tripSeatRepository
            .findByTripInstanceAndSeatNumberForUpdate(
                    instance.getId(), newSeatNumber
            )
            .orElseThrow(() ->
                    new NoSuchElementException("New seat not found"));

    if (newSeat.getStatus() != SeatStatus.AVAILABLE) {
        return Map.of("success", false, "message", "Seat not available");
    }

    genderValidator.validate(newSeat, booking.getPassengerGender());

    // 🔄 Release old seat
    TripSeat oldSeat = booking.getTripSeat();
    oldSeat.markAsAvailable();
    tripSeatRepository.save(oldSeat);

    // 🔒 Book new seat
    newSeat.markAsBooked(
            booking.getPassengerGender(),
            userId,
            booking.getTravelDate()
    );
    tripSeatRepository.save(newSeat);

    // 🔁 Update booking
    booking.setSeatNumber(newSeatNumber);
    booking.setTripSeat(newSeat);
    bookingRepository.save(booking);

    // 🧾 Save seat change history
    SeatChangeHistory history = new SeatChangeHistory();
    history.setBookingCode(bookingCode);
    history.setUserId(userId);
    history.setUserName(booking.getUser().getName());

    history.setBusId(bus.getId());
    history.setBusName(bus.getBusName());

    history.setTripId(trip.getId());
    history.setSource(trip.getSource());
    history.setDestination(trip.getDestination());

    history.setTravelDate(booking.getTravelDate());
    history.setOldSeatNumber(oldSeatNumber);
    history.setNewSeatNumber(newSeatNumber);
    history.setChangedAt(now);
    history.setStatus("SUCCESS");

    seatChangeHistoryRepository.save(history);

    return Map.of(
            "success", true,
            "bookingCode", bookingCode,
            "oldSeat", oldSeatNumber,
            "newSeat", newSeatNumber,
            "changedAt", now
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

    TripSeat seat = tripSeatRepository.findById(seatId)
            .orElseThrow(() ->
                    new NoSuchElementException("Seat not found with id: " + seatId)
            );

    if (seat.getStatus() == SeatStatus.AVAILABLE) {
        return Map.of(
                "success", false,
                "message", "Seat is already available"
        );
    }

    boolean wasBooked = seat.getStatus() == SeatStatus.BOOKED;

    seat.markAsAvailable();
    tripSeatRepository.save(seat);

    // ✅ FIX: update TripInstance counts
    if (wasBooked && seat.getTripInstance() != null) {
        TripInstance instance = seat.getTripInstance();
        instance.setAvailableSeats(instance.getAvailableSeats() + 1);
        instance.setRemainingSeats(instance.getRemainingSeats() + 1);
        tripInstanceRepository.save(instance);
    }

    return Map.of(
            "success", true,
            "seatNumber", seat.getSeatNumber(),
            "status", "AVAILABLE"
    );
}




    /* ---------------- CHECK AVAILABILITY ---------------- */
@Transactional(readOnly = true)
public boolean isSeatAvailable(
        Trip trip,
        LocalDate travelDate,
        String seatNumber
) {

    TripInstance instance =
            tripInstanceService.getOrCreateInstance(trip, travelDate);

    TripSeat seat = tripSeatRepository
            .findByTripInstanceAndSeatNumber(
                    instance.getId(),
                    seatNumber
            )
            .orElseThrow(() ->
                    new NoSuchElementException("Seat not found")
            );

    // HELD but not expired → NOT available
    if (seat.getStatus() == SeatStatus.HELD
            && seat.getHoldExpiry() != null
            && seat.getHoldExpiry().isAfter(LocalDateTime.now())) {
        return false;
    }

    return seat.getStatus() == SeatStatus.AVAILABLE;
}


@Transactional(readOnly = true)
public boolean isSeatAvailable(
        Long tripId,
        LocalDate travelDate,
        String seatNumber
) {

    if (tripId == null || travelDate == null ||
        seatNumber == null || seatNumber.isBlank()) {
        return false;
    }

    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new NoSuchElementException("Trip not found"));

    return isSeatAvailable(trip, travelDate, seatNumber);
}





    /* ---------------- NEARBY GENDER ---------------- */
@Transactional(readOnly = true)
public List<Map<String, String>> getNearbySeatsGender(
        Long tripId,
        LocalDate travelDate,
        String seatNumber
) {

    /* -------- Validation -------- */
    if (tripId == null || travelDate == null ||
            seatNumber == null || seatNumber.isBlank()) {
        return List.of();
    }

    /* -------- Trip & Instance -------- */
    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() ->
                    new NoSuchElementException("Trip not found with id: " + tripId)
            );

    TripInstance instance =
            tripInstanceService.getOrCreateInstance(trip, travelDate);

    /* -------- Find nearby seat numbers (INSTANCE BASED) -------- */
    List<String> nearbySeatNumbers =
            getNearbySeats(instance, seatNumber); // ✅ CORRECT

    if (nearbySeatNumbers.isEmpty()) {
        return List.of();
    }

    /* -------- Fetch nearby seats -------- */
    List<TripSeat> nearbySeats =
            tripSeatRepository.findNearbySeats(
                    instance.getId(),
                    nearbySeatNumbers
            );

    /* -------- Build response -------- */
    List<Map<String, String>> result = new ArrayList<>();

    for (TripSeat seat : nearbySeats) {
        result.add(Map.of(
                "seatNumber", seat.getSeatNumber(),
                "gender",
                seat.getPassengerGender() != null
                        ? seat.getPassengerGender()
                        : "NONE"
        ));
    }

    return result;
}



    /* ---------------- BEST GROUP SUGGESTION ---------------- */
    /**
     * Suggests the best available group based on consecutive seats and availability
     */
   @Transactional(readOnly = true)
public Map<String, Object> suggestBestGroup(
        Long tripId,
        LocalDate travelDate,
        int passengerCount
) {

    if (passengerCount <= 0) {
        return Map.of("success", false, "message", "Invalid passenger count");
    }

    Trip trip = tripRepository.findById(tripId).orElseThrow();
    TripInstance instance =
            tripInstanceService.getOrCreateInstance(trip, travelDate);

    List<TripSeat> seats =
            tripSeatRepository.findAvailableByTripInstance(instance.getId());

    seats.sort(Comparator.comparing(TripSeat::getSeatRow)
            .thenComparing(s ->
                    s.getSeatNumber().endsWith("A") || s.getSeatNumber().endsWith("C") ? 0 : 1));

    if (seats.size() < passengerCount) {
        return Map.of("success", false, "message", "No suitable group found");
    }

    List<TripSeat> bestGroup =
            seats.subList(0, passengerCount);

    return Map.of(
            "success", true,
            "groupSeatNumbers",
            bestGroup.stream().map(TripSeat::getSeatNumber).toList(),
            "seatDetails",
            bestGroup.stream().map(this::mapToDTO).toList()
    );
}



    /* ---------------- CHANGE GROUP ---------------- */
  @Transactional
public Map<String, Object> changeGroupSeats(
        String bookingCode,
        String newGroupId,
        LocalDate travelDate
) {

    List<Bookings> bookings =
            bookingRepository.findAllByBookingCode(bookingCode);

    if (bookings.isEmpty()) {
        return Map.of("success", false, "message", "Invalid booking code");
    }

    Trip trip = bookings.get(0).getTrip();
    Long userId = bookings.get(0).getUser().getId();

    /* 🔥 FIX: DO NOT pass travelDate */
    cancelSeatsByBookingCode(bookingCode, null);

    Map<String, Object> groupResponse =
            getGroupSeats(trip.getId(), travelDate, bookings.size());

    Map<String, List<String>> groups =
            (Map<String, List<String>>) groupResponse.get("groups");

    if (groups == null || !groups.containsKey(newGroupId)) {
        return Map.of("success", false, "message", "Invalid new group ID");
    }

    List<String> newSeats = groups.get(newGroupId);

    holdMultipleSeats(trip.getId(), travelDate, newSeats, userId);
    return bookMultipleSeats(trip.getId(), travelDate, newSeats, userId);
}



    /* ---------------- HELPER METHODS ---------------- */

    /**
     * Helper method to release expired holds (used by scheduled cleanup)
     * Note: This method is primarily used by the scheduled cleanup task.
     * Individual seat cleanup happens through markAsAvailable() which calls clearHold()
     */@Transactional
private void cleanupExpiredHold(Long seatId) {

    tripSeatRepository.findById(seatId).ifPresent(seat -> {

        if (seat.getStatus() == SeatStatus.HELD
                && seat.getHoldExpiry() != null
                && seat.getHoldExpiry().isBefore(LocalDateTime.now())) {

            seat.markAsAvailable();
            tripSeatRepository.save(seat);

            // 🔥 IMPORTANT: restore instance seat counts
            TripInstance instance = seat.getTripInstance();
            if (instance != null) {
                instance.setRemainingSeats(instance.getRemainingSeats() + 1);
                instance.setAvailableSeats(instance.getAvailableSeats() + 1);
                tripInstanceRepository.save(instance);
            }
        }
    });
}



    /**
     * Get nearby seat numbers for gender-based blocking
     */
private List<String> getNearbySeats(
        TripInstance instance,
        String seatNumber
) {

    if (instance == null || seatNumber == null || seatNumber.isBlank()) {
        return List.of();
    }

    /* -------- Load seats safely (avoid LAZY issues) -------- */
    List<TripSeat> seats = new ArrayList<>(instance.getSeats());

    if (seats.isEmpty()) {
        return List.of();
    }

    /* -------- Sort seats numerically -------- */
    seats.sort(Comparator.comparing(this::seatSortKey));

    /* -------- Find index of requested seat -------- */
    int index = -1;
    for (int i = 0; i < seats.size(); i++) {
        if (seatNumber.equals(seats.get(i).getSeatNumber())) {
            index = i;
            break;
        }
    }

    /* -------- Seat not found in this instance -------- */
    if (index == -1) {
        return List.of();
    }

    /* -------- Collect nearby seats -------- */
    List<String> nearby = new ArrayList<>(2);

    if (index > 0) {
        nearby.add(seats.get(index - 1).getSeatNumber());
    }

    if (index < seats.size() - 1) {
        nearby.add(seats.get(index + 1).getSeatNumber());
    }

    return nearby;
}


    /**
     * Helper to sort seat numbers numerically
     */
    private int seatSortKey(TripSeat seat) {
    String numberPart = seat.getSeatNumber().replaceAll("[^0-9]", "");
    return numberPart.isEmpty() ? 0 : Integer.parseInt(numberPart);
}


   
    /* ---------------- GROUP SEAT SEARCH ---------------- */
    /**
     * Gets available seat groups for a trip
     * Returns groups with consecutive seat numbers
     * Response includes group name, seat numbers, and seat details
     */
   @Transactional(readOnly = true)
public Map<String, Object> getGroupSeats(
        Long tripId,
        LocalDate travelDate,
        int passengerCount
) {

    if (passengerCount <= 0) {
        return Map.of("success", false, "message", "Invalid passenger count");
    }

    // ---------- Trip & Instance ----------
    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new NoSuchElementException("Trip not found"));

    TripInstance instance =
            tripInstanceService.getOrCreateInstance(trip, travelDate);

    // ---------- Available seats (INSTANCE BASED) ----------
    List<TripSeat> availableSeats =
            tripSeatRepository.findAvailableByTripInstance(instance.getId());

    if (availableSeats.isEmpty()) {
        return Map.of(
                "success", false,
                "message", "No seats available for selected date"
        );
    }

    // ---------- Sort by seat number ----------
    availableSeats.sort(Comparator.comparing(this::seatSortKey));

    // ---------- Find consecutive groups ----------
    List<List<TripSeat>> possibleGroups = new ArrayList<>();
    List<TripSeat> currentGroup = new ArrayList<>();

    for (TripSeat seat : availableSeats) {

        if (currentGroup.isEmpty()) {
            currentGroup.add(seat);
        } else {
            String prevSeat =
                    currentGroup.get(currentGroup.size() - 1).getSeatNumber();

            try {
                int prevNum =
                        Integer.parseInt(prevSeat.replaceAll("[^0-9]", ""));
                int currNum =
                        Integer.parseInt(seat.getSeatNumber().replaceAll("[^0-9]", ""));

                if (currNum == prevNum + 1) {
                    currentGroup.add(seat);
                } else {
                    currentGroup.clear();
                    currentGroup.add(seat);
                }

            } catch (NumberFormatException e) {
                currentGroup.clear();
                currentGroup.add(seat);
            }
        }

        if (currentGroup.size() == passengerCount) {
            possibleGroups.add(new ArrayList<>(currentGroup));
            currentGroup.remove(0); // sliding window
        }
    }

    if (possibleGroups.isEmpty()) {
        return Map.of(
                "success", false,
                "message", "No consecutive group seats available"
        );
    }

    // ---------- Build response maps ----------
    Map<String, List<String>> groupsMap = new LinkedHashMap<>();
    Map<String, List<TripSeatResponseDTO>> groupsWithDetails = new LinkedHashMap<>();

    int index = 1;
    for (List<TripSeat> group : possibleGroups) {
        String groupName = "G" + index++;
        groupsMap.put(
                groupName,
                group.stream()
                        .map(TripSeat::getSeatNumber)
                        .toList()
        );
        groupsWithDetails.put(
                groupName,
                group.stream()
                        .map(this::mapToDTO)
                        .toList()
        );
    }

    List<TripSeat> bestGroup = possibleGroups.get(0);

    // ---------- FINAL RESPONSE ----------
    return Map.of(
            "success", true,
            "tripId", tripId,
            "travelDate", travelDate,
            "requestedCount", passengerCount,
            "totalGroupsFound", groupsMap.size(),
            "groups", groupsMap,
            "groupsWithDetails", groupsWithDetails,
            "bestGroup",
            bestGroup.stream()
                    .map(TripSeat::getSeatNumber)
                    .toList(),
            "bestGroupDetails",
            bestGroup.stream()
                    .map(this::mapToDTO)
                    .toList()
    );
}

    /* ---------------- SEAT SUGGESTION ---------------- */
  @Transactional(readOnly = true)
public Map<String, Object> suggestBestAvailableSeats(
        Long tripId,
        LocalDate travelDate,
        int count
) {

    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new NoSuchElementException("Trip not found"));

    TripInstance instance =
            tripInstanceService.getOrCreateInstance(trip, travelDate);

    List<String> seats = instance.getSeats().stream()
            .filter(s -> s.getStatus() == SeatStatus.AVAILABLE)
            .sorted(Comparator.comparing(this::seatSortKey))
            .limit(count)
            .map(TripSeat::getSeatNumber)
            .toList();

    return Map.of(
            "success", true,
            "tripId", tripId,
            "travelDate", travelDate,
            "suggestedSeats", seats
    );
}


@Transactional(readOnly = true)
public Map<String, Object> suggestSeatsBasedOnHistory(
        Long userId,
        int count
) {

    List<String> pastSeats =
            bookingRepository.findSeatsByUserId(userId)
                    .stream()
                    .limit(count)
                    .toList();

    return Map.of(
            "success", true,
            "suggestedSeats", pastSeats
    );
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
        TripInstance instance,     // ✅ REQUIRED
        Long userId,
        String passengerGender
) {

    /* -------- VALIDATION -------- */
    if (seat == null || trip == null || instance == null || userId == null) {
        throw new IllegalArgumentException("Invalid booking snapshot data");
    }

    Bookings booking = new Bookings();

    /* -------- CORE RELATIONS -------- */
    booking.setTrip(trip);
    booking.setTripInstance(instance);          // ✅ CRITICAL FIX
    booking.setTripSeat(seat);

    User user = userRepository.findById(userId)
            .orElseThrow(() -> new NoSuchElementException("User not found"));
    booking.setUser(user);

    /* -------- BOOKING IDENTITY -------- */
    booking.setSeatNumber(seat.getSeatNumber());
    booking.setBookingCode(RandomStringUtils.randomAlphanumeric(8).toUpperCase());
    booking.setStatus("BOOKED");

    LocalDateTime bookingTime = LocalDateTime.now();
    booking.setBookingTime(bookingTime);

    /* -------- SNAPSHOT DATA -------- */
    booking.setPassengerGender(
            passengerGender != null && !passengerGender.isBlank()
                    ? passengerGender
                    : "N"
    );

    // ✅ DATE COMES FROM TripInstance (NOT Trip)
    booking.setTravelDate(instance.getTravelDate());

    booking.setHoldUserIdSnapshot(seat.getHoldUserId());
    booking.setGenderHoldSnapshot(seat.getGenderHold());

    booking.setFromLocation(trip.getSource());
    booking.setToLocation(trip.getDestination());

    /* -------- DEPARTURE / ARRIVAL -------- */
    if (trip.getDepartureTime() != null) {
        booking.setDepartureTime(
                trip.getDepartureTime().atDate(instance.getTravelDate())
        );
    }

    if (trip.getArrivalTime() != null) {
        booking.setArrivalTime(
                trip.getArrivalTime().atDate(instance.getTravelDate())
        );
    }

    /* -------- PRICING -------- */
 double price = pricingService.calculateDynamicPrice(
        trip.getId(),
        instance.getTravelDate(),
        seat,
        bookingTime
);


    booking.setPrice(price);

    bookingRepository.save(booking);
}


    /**
     * Scheduled cleanup for expired gender-based holds
     */
  /**
 * Scheduled cleanup for expired seat holds
 */
@Scheduled(fixedDelay = 60000) // every 1 minute
@Transactional
public void cleanupExpiredHolds() {

    LocalDateTime now = LocalDateTime.now();

    int releasedCount = tripSeatRepository.releaseExpiredHolds(
            SeatStatus.HELD,
            SeatStatus.AVAILABLE,
            now
    );

    // Ensure persistence context is clean
    entityManager.clear();

    // Optional: log for monitoring
    if (releasedCount > 0) {
        log.info("Released {} expired seat holds", releasedCount);
    }
}


    


}
