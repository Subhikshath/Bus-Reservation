package mini.projectt.BusReservation.service.ownerService;

import jakarta.transaction.Transactional;
import mini.projectt.BusReservation.dto.adminDTO.TripDTO;
import mini.projectt.BusReservation.enums.BusStatus;
import mini.projectt.BusReservation.enums.OwnerStatus;
import mini.projectt.BusReservation.enums.TripStatus;
import mini.projectt.BusReservation.enums.TripType;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripInstance;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.TripRepository;
import mini.projectt.BusReservation.repository.ownerRepository.TripInstanceRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TripService {

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private BusService busService;

    @Autowired
        private TripInstanceService tripInstanceService;

        @Autowired
        private TripInstanceRepository tripInstanceRepository;

        @Autowired
        private BookingRepository bookingRepository;


    /* =================== ADD TRIP =================== */
    @Transactional
    public Trip addTrip(TripDTO dto) {

        Bus bus = busService.getBusByIdentifier(
                dto.getBusNo(),
                dto.getBusName()
        );

        if (bus == null) {
            throw new RuntimeException("Bus not found");
        }

        return createTrip(dto, bus);
    }

    /* =================== DELETE TRIP =================== */
    @Transactional
    public void deleteTrip(Long tripId) {

        Trip trip = getTripById(tripId);

        // ❗ Seats & instances are handled elsewhere
        tripRepository.delete(trip);
    }

    /* =================== UPDATE TRIP =================== */
    @Transactional
    public Trip updateTrip(Long id, TripDTO dto) {

        Trip trip = tripRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("❌ Trip not found with id " + id)
                );

        trip.setSource(dto.getSource());
        trip.setDestination(dto.getDestination());
        trip.setDepartureTime(dto.getDepartureTime());
        trip.setArrivalTime(dto.getArrivalTime());
        trip.setPrice(dto.getPrice());
        trip.setTripType(dto.getTripType());

        if (dto.getTripType() == TripType.ONE_TIME) {
            trip.setTravelDate(dto.getTravelDate());
        } else {
            trip.setTravelDate(null);
        }

        if (dto.getBusNo() != null || dto.getBusName() != null) {
            trip.setBus(
                    busService.getBusByIdentifier(
                            dto.getBusNo(),
                            dto.getBusName()
                    )
            );
        }

        return tripRepository.save(trip);
    }

    /* =================== PATCH TRIP =================== */
    @Transactional
    public Trip patchTrip(Long id, Map<String, Object> updates) {

        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("❌ Trip not found"));

        updates.forEach((key, value) -> {
            switch (key) {

                case "busNo" ->
                        trip.setBus(
                                busService.getBusByIdentifier(value.toString(), null)
                        );

                case "busName" ->
                        trip.setBus(
                                busService.getBusByIdentifier(null, value.toString())
                        );

                case "source" ->
                        trip.setSource(value.toString());

                case "destination" ->
                        trip.setDestination(value.toString());

                case "travelDate" ->
                        trip.setTravelDate(LocalDate.parse(value.toString()));

                case "departureTime" ->
                        trip.setDepartureTime(
                                java.time.LocalTime.parse(value.toString())
                        );

                case "arrivalTime" ->
                        trip.setArrivalTime(
                                java.time.LocalTime.parse(value.toString())
                        );

                case "price" ->
                        trip.setPrice(Double.parseDouble(value.toString()));

                case "tripType" ->
                        trip.setTripType(
                                TripType.valueOf(value.toString())
                        );

                default ->
                        throw new RuntimeException("❌ Invalid field: " + key);
            }
        });

        return tripRepository.save(trip);
    }

    /* =================== GET TRIPS =================== */

    public List<Trip> getAllTrips() {
        return tripRepository.findAll();
    }

    public Trip getTripById(Long id) {
        return tripRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("❌ Trip not found with id " + id)
                );
    }

    public List<Trip> getTripsByBus(Long busId) {
        return tripRepository.findByBus_Id(busId);
    }

    /**
     * DAILY trips → always included
     * ONE_TIME trips → only for given date
     */
    public List<Trip> getTripsForDate(LocalDate date) {

        List<Trip> dailyTrips =
                tripRepository.findByTripType(TripType.DAILY);

        List<Trip> oneTimeTrips =
                tripRepository.findByTripTypeAndTravelDate(
                        TripType.ONE_TIME, date
                );

        List<Trip> result = new ArrayList<>();
        result.addAll(dailyTrips);
        result.addAll(oneTimeTrips);

        return result;
    }

    /* =================== ADMIN REQUEST FLOW =================== */

    @Transactional
public Trip addTripFromRequest(TripDTO dto, Bus bus) {

    Trip trip = new Trip();

    trip.setBus(bus);
    trip.setSource(dto.getSource());
    trip.setDestination(dto.getDestination());
    trip.setDepartureTime(dto.getDepartureTime());
    trip.setArrivalTime(dto.getArrivalTime());
    trip.setPrice(dto.getPrice());
    trip.setTripType(dto.getTripType());
    trip.setStatus(TripStatus.ACTIVE);

    // 🔥🔥🔥 THIS IS THE FIX 🔥🔥🔥
    int totalSeats = bus.getTotalSeats();
    trip.setAvailableSeats(totalSeats);
    trip.setRemainingSeats(totalSeats);

    // ONE_TIME trip
    if (dto.getTripType() == TripType.ONE_TIME) {
        trip.setTravelDate(dto.getTravelDate());
    }

    // DAILY trip
    if (dto.getTripType() == TripType.DAILY) {
        trip.setStartDate(dto.getstartDate());
        trip.setEndDate(dto.getendDate());
    }

    return tripRepository.save(trip);
}


    /* =================== INTERNAL HELPER =================== */

 @Transactional
public Bookings createBooking(
        Bookings booking,
        LocalDate travelDate
) {

    Trip trip = booking.getTrip();
    Bus bus = trip.getBus();

    // OWNER & BUS CHECK
    if (bus.getOwner().getStatus() != OwnerStatus.ACTIVE) {
        throw new RuntimeException("Owner restricted");
    }

    if (bus.getStatus() != BusStatus.ACTIVE) {
        throw new RuntimeException("Bus inactive");
    }

    // 🔑 INSTANCE BASED AVAILABILITY
    TripInstance instance =
            tripInstanceService.getOrCreateInstance(trip, travelDate);

    if (instance.getRemainingSeats() <= 0) {
        throw new RuntimeException("No seats available");
    }

    booking.setBookingCode(
            UUID.randomUUID().toString().substring(0, 8).toUpperCase()
    );
    booking.setStatus("BOOKED");

    instance.setRemainingSeats(instance.getRemainingSeats() - 1);

    tripInstanceRepository.save(instance);
    return bookingRepository.save(booking);
}


private Trip createTrip(TripDTO dto, Bus bus) {

    Trip trip = new Trip();
    trip.setBus(bus);
    trip.setSource(dto.getSource());
    trip.setDestination(dto.getDestination());
    trip.setDepartureTime(dto.getDepartureTime());
    trip.setArrivalTime(dto.getArrivalTime());
    trip.setPrice(dto.getPrice());
    trip.setTripType(dto.getTripType());

    if (dto.getTripType() == TripType.ONE_TIME) {
        trip.setTravelDate(dto.getTravelDate());
        trip.setStartDate(null);
        trip.setEndDate(null);
    } else {
        trip.setTravelDate(null);
        trip.setStartDate(dto.getstartDate());
        trip.setEndDate(dto.getendDate());
    }

    return tripRepository.save(trip);
}



}
