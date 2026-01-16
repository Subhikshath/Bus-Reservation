package mini.projectt.BusReservation.service.ownerService;

import java.util.List;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.enums.SeatStatus;
import mini.projectt.BusReservation.model.bus.BusSeat;
import mini.projectt.BusReservation.model.trip.TripInstance;
import mini.projectt.BusReservation.model.trip.TripSeat;
import mini.projectt.BusReservation.repository.BusSeatRepository;
import mini.projectt.BusReservation.repository.TripSeatRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class TripInstanceSeatService {

    private final TripSeatRepository tripSeatRepo;

    /* ================= LOCKED SEAT FETCH ================= */

    public TripSeat getSeatForUpdate(
            TripInstance instance,
            String seatNumber
    ) {
        return tripSeatRepo
                .findByTripInstanceAndSeatNumberForUpdate(
                        instance.getId(),
                        seatNumber
                )
                .orElseThrow(() ->
                        new RuntimeException("Seat not found: " + seatNumber)
                );
    }
}
