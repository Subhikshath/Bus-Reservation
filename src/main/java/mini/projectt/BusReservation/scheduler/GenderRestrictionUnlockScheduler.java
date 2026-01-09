package mini.projectt.BusReservation.scheduler;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.enums.GenderRestriction;
import mini.projectt.BusReservation.model.trip.TripSeat;
import mini.projectt.BusReservation.repository.TripSeatRepository;

@Component
@RequiredArgsConstructor
public class GenderRestrictionUnlockScheduler {

    private final TripSeatRepository tripSeatRepository;

    /**
     * Runs every 5 minutes
     * Unlocks gender-restricted seats whose unlock time has passed
     */
    @Scheduled(fixedRate = 300_000) // 5 minutes
    @Transactional
    public void unlockExpiredRestrictions() {

        LocalDateTime now = LocalDateTime.now();

        List<TripSeat> seats =
                tripSeatRepository
                        .findByGenderRestrictionAndRestrictionUnlockAtBefore(
                                GenderRestriction.FEMALE,
                                now
                        );

        if (seats.isEmpty()) {
            return;
        }

        for (TripSeat seat : seats) {
            seat.setGenderRestriction(GenderRestriction.NONE);
            seat.setRestrictionUnlockAt(null);
        }

        tripSeatRepository.saveAll(seats);
    }
}
