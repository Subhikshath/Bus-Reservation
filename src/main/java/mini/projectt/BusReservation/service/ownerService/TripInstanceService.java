package mini.projectt.BusReservation.service.ownerService;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripInstance;
import mini.projectt.BusReservation.model.trip.TripSeat;
import mini.projectt.BusReservation.enums.SeatStatus;
import mini.projectt.BusReservation.model.bus.BusSeat;
import mini.projectt.BusReservation.repository.ownerRepository.TripInstanceRepository;
import mini.projectt.BusReservation.repository.TripSeatRepository;
import mini.projectt.BusReservation.repository.BusSeatRepository;


@Service
@RequiredArgsConstructor
public class TripInstanceService {

    private final TripInstanceRepository tripInstanceRepo;
    private final BusSeatRepository busSeatRepo;
    private final TripSeatRepository tripSeatRepo;

    @Transactional
    public TripInstance getOrCreateInstance(
            Trip trip,
            LocalDate date
    ) {
        return tripInstanceRepo
                .findByTripAndTravelDate(trip, date)
                .orElseGet(() -> createInstance(trip, date));
    }

    private TripInstance createInstance(Trip trip, LocalDate date) {

        TripInstance instance = new TripInstance();
        instance.setTrip(trip);
        instance.setTravelDate(date);
        instance.setAvailableSeats(trip.getBus().getTotalSeats());
        instance.setRemainingSeats(trip.getBus().getTotalSeats());

        TripInstance saved = tripInstanceRepo.save(instance);

        generateSeatsForInstance(saved);

        return saved;
    }

    private void generateSeatsForInstance(TripInstance instance) {

        List<BusSeat> busSeats =
                busSeatRepo.findByBus_Id(
                        instance.getTrip().getBus().getId()
                );

        List<TripSeat> seats = busSeats.stream().map(busSeat -> {
            TripSeat ts = new TripSeat();
            ts.setTripInstance(instance);
            ts.setBusSeat(busSeat);
            ts.setSeatNumber(busSeat.getSeatNumber());
            ts.setSeatType(busSeat.getSeatType());
            ts.setSeatRow(busSeat.getSeatRow());
            ts.setSeatPosition(busSeat.getSeatPosition());
            ts.setStatus(SeatStatus.AVAILABLE);
            return ts;
        }).toList();

        tripSeatRepo.saveAll(seats);
    }
}
