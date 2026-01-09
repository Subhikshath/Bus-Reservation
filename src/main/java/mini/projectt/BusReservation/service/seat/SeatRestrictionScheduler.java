package mini.projectt.BusReservation.service.seat;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import mini.projectt.BusReservation.enums.GenderRestriction;
import mini.projectt.BusReservation.model.trip.TripSeat;
import mini.projectt.BusReservation.repository.TripSeatRepository;

@Component
@RequiredArgsConstructor
public class SeatRestrictionScheduler {

    private final TripSeatRepository tripSeatRepository;

    // Runs every 5 minutes
    @Scheduled(fixedRate = 300_000)
    @Transactional
    public void unlockExpiredRestrictions() {

        List<TripSeat> seats =
                tripSeatRepository
                        .findByGenderRestrictionAndRestrictionUnlockAtBefore(
                                GenderRestriction.FEMALE,
                                LocalDateTime.now()
                        );

        for (TripSeat seat : seats) {
            seat.setGenderRestriction(GenderRestriction.NONE);
            seat.setRestrictionUnlockAt(null);
        }

        tripSeatRepository.saveAll(seats);
    }
}
