package mini.projectt.BusReservation.service.ownerService;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.enums.SeatStatus;
import mini.projectt.BusReservation.model.bus.BusSeat;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripInstance;
import mini.projectt.BusReservation.model.trip.TripSeat;
import mini.projectt.BusReservation.repository.BusSeatRepository;
import mini.projectt.BusReservation.repository.TripSeatRepository;
import mini.projectt.BusReservation.repository.ownerRepository.TripInstanceRepository;

@Service
@RequiredArgsConstructor
public class TripInstanceService {

    private final TripInstanceRepository tripInstanceRepo;
    private final BusSeatRepository busSeatRepo;
    private final TripSeatRepository tripSeatRepo;

    /**
     * 🔁 Used for DAILY & ONE_TIME trips
     * Creates TripInstance lazily per date
     */
    @Transactional
    public TripInstance getOrCreateInstance(
            Trip trip,
            LocalDate date
    ) {
        return tripInstanceRepo
                .findByTripAndTravelDate(trip, date)
                .orElseGet(() -> createInstance(trip, date));
    }

    /* ================= PRIVATE HELPERS ================= */

    @Transactional
    private TripInstance createInstance(Trip trip, LocalDate date) {

        int totalSeats = trip.getBus().getTotalSeats();

        TripInstance instance = new TripInstance();
        instance.setTrip(trip);
        instance.setTravelDate(date);
        instance.setAvailableSeats(totalSeats);
        instance.setRemainingSeats(totalSeats);

        TripInstance savedInstance = tripInstanceRepo.save(instance);

        generateSeatsForInstance(savedInstance);

        return savedInstance;
    }

    /**
     * 🔥 Generates seats for a specific TripInstance
     * Uses BusSeat as template
     */
    private void generateSeatsForInstance(TripInstance instance) {

        List<BusSeat> busSeats =
                busSeatRepo.findByBus_Id(
                        instance.getTrip().getBus().getId()
                );

        if (busSeats.isEmpty()) {
            throw new RuntimeException(
                    "No bus seats found for bus " +
                    instance.getTrip().getBus().getId()
            );
        }

        List<TripSeat> seats = busSeats.stream().map(busSeat -> {

            TripSeat ts = new TripSeat();

            // 🔗 REQUIRED (fixes your error)
            ts.setTripInstance(instance);
            ts.setBusSeat(busSeat);

            // 🔢 Seat identity
            ts.setSeatNumber(busSeat.getSeatNumber());
            ts.setSeatType(busSeat.getSeatType());
            ts.setSeatRow(busSeat.getSeatRow());
            ts.setSeatLevel(busSeat.getSeatLevel());
            ts.setSeatPosition(busSeat.getSeatPosition());
            ts.setSeatBatch(busSeat.getSeatBatch());

            // 🔐 Seat state
            ts.setStatus(SeatStatus.AVAILABLE);

            return ts;
        }).toList();

        tripSeatRepo.saveAll(seats);

        // 🔗 Maintain bidirectional consistency
        instance.getSeats().addAll(seats);
    }
}
