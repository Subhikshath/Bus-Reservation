package mini.projectt.BusReservation.service.ownerService;

import jakarta.transaction.Transactional;
import mini.projectt.BusReservation.dto.adminDTO.TripDTO;
import mini.projectt.BusReservation.enums.SeatStatus;
import mini.projectt.BusReservation.enums.TripType;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.bus.BusSeat;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripSeat;
import mini.projectt.BusReservation.repository.BusSeatRepository;
import mini.projectt.BusReservation.repository.TripRepository;
import mini.projectt.BusReservation.repository.TripSeatRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TripService {

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private TripSeatRepository tripSeatRepository;

    @Autowired
    private BusSeatRepository busSeatRepository;

    @Autowired
    private BusService busService;

    /* =================== ADD TRIP =================== */
   @Transactional
public Trip addTrip(TripDTO dto) {

    Bus bus = busService.getBusByIdentifier(dto.getBusNo(), dto.getBusName());
    if (bus == null) {
        throw new RuntimeException("Bus not found");
    }

    return createTripAndSeats(dto, bus);
}



    /* =================== DELETE TRIP =================== */
    @Transactional
    public void deleteTrip(Long tripId) {

        Trip trip = getTripById(tripId);

        // delete seats first (important if cascade is not used)
        tripSeatRepository.deleteAllByTrip_Id(tripId);

        // delete trip
        tripRepository.delete(trip);
    }

    /* =================== UPDATE TRIP =================== */
    @Transactional
    public Trip updateTrip(Long id, TripDTO dto) {

        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("❌ Trip not found with id " + id));

        trip.setSource(dto.getSource());
        trip.setDestination(dto.getDestination());
        trip.setDepartureTime(dto.getDepartureTime());
        trip.setArrivalTime(dto.getArrivalTime());
        trip.setTravelDate(dto.getTravelDate());
        trip.setPrice(dto.getPrice());
        trip.setTripType(dto.getTripType());

        if (dto.getBusNo() != null || dto.getBusName() != null) {
            trip.setBus(
                    busService.getBusByIdentifier(dto.getBusNo(), dto.getBusName())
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
                        trip.setBus(busService.getBusByIdentifier(value.toString(), null));
                case "busName" ->
                        trip.setBus(busService.getBusByIdentifier(null, value.toString()));
                case "source" ->
                        trip.setSource(value.toString());
                case "destination" ->
                        trip.setDestination(value.toString());
                case "travelDate" ->
                        trip.setTravelDate(LocalDate.parse(value.toString()));
                case "departureTime" ->
                        trip.setDepartureTime(java.time.LocalTime.parse(value.toString()));
                case "arrivalTime" ->
                        trip.setArrivalTime(java.time.LocalTime.parse(value.toString()));
                case "price" ->
                        trip.setPrice(Double.parseDouble(value.toString()));
                case "tripType" ->
                        trip.setTripType(TripType.valueOf(value.toString()));
                default ->
                        throw new RuntimeException("❌ Invalid field: " + key);
            }
        });

        if (trip.getAvailableSeats() > trip.getBus().getTotalSeats()) {
            throw new RuntimeException("❌ Available seats cannot exceed bus total seats");
        }

        return tripRepository.save(trip);
    }

    /* =================== GET TRIPS =================== */

    public List<Trip> getAllTrips() {
        return tripRepository.findAll();
    }

    public Trip getTripById(Long id) {
        return tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("❌ Trip not found with id " + id));
    }

    public List<Trip> getTripsByBus(Long busId) {
        return tripRepository.findByBus_Id(busId);
    }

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


   @Transactional
public Trip addTripFromRequest(TripDTO dto, Bus bus) {

    if (bus == null) {
        throw new RuntimeException("Bus not attached to request");
    }

    return createTripAndSeats(dto, bus);
}

@Transactional
private Trip createTripAndSeats(TripDTO dto, Bus bus) {

    if (bus == null) {
        throw new RuntimeException("Bus not found");
    }

    Trip trip = new Trip();
    trip.setBus(bus);
    trip.setSource(dto.getSource());
    trip.setDestination(dto.getDestination());
    trip.setDepartureTime(dto.getDepartureTime());
    trip.setArrivalTime(dto.getArrivalTime());
    trip.setPrice(dto.getPrice());
    trip.setAvailableSeats(bus.getTotalSeats());
    trip.setRemainingSeats(bus.getTotalSeats());

    if (dto.getTripType() == TripType.DAILY) {
        trip.setTripType(TripType.DAILY);
        trip.setTravelDate(null);
    } else {
        trip.setTripType(TripType.ONE_TIME);
        trip.setTravelDate(dto.getTravelDate());
    }

    Trip savedTrip = tripRepository.save(trip);

    // 🔥 Generate trip seats
    List<BusSeat> busSeats = busSeatRepository.findByBus_Id(bus.getId());
    if (busSeats.isEmpty()) {
        throw new RuntimeException("No seats found for bus " + bus.getId());
    }

    List<TripSeat> tripSeats = new ArrayList<>();

    for (BusSeat busSeat : busSeats) {
        TripSeat ts = new TripSeat();
        ts.setTrip(savedTrip);
        ts.setBus(bus);
        ts.setBusSeat(busSeat);
        ts.setSeatNumber(busSeat.getSeatNumber());
        ts.setSeatPosition(busSeat.getSeatPosition());
        ts.setSeatType(busSeat.getSeatType());
        ts.setSeatLevel(busSeat.getSeatLevel());
        ts.setSeatRow(busSeat.getSeatRow());
        ts.setSeatBatch(busSeat.getSeatBatch());
        ts.setStatus(SeatStatus.AVAILABLE);
        tripSeats.add(ts);
    }

    tripSeatRepository.saveAll(tripSeats);

    return savedTrip;
}



}
