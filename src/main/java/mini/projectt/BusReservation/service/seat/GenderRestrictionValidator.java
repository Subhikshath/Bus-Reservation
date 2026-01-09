package mini.projectt.BusReservation.service.seat;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import mini.projectt.BusReservation.enums.GenderRestriction;
import mini.projectt.BusReservation.model.trip.TripSeat;

@Component
public class GenderRestrictionValidator {

    public void validate(TripSeat seat, String gender) {

        // If no restriction → allow
        if (seat.getGenderRestriction() == GenderRestriction.NONE) {
            return;
        }

        // If restriction expired → allow
        if (seat.getRestrictionUnlockAt() != null
                && LocalDateTime.now().isAfter(seat.getRestrictionUnlockAt())) {
            return;
        }

        // Restriction active → only FEMALE allowed
        if (!"F".equalsIgnoreCase(gender)) {
            throw new RuntimeException(
                "This seat is reserved for women until "
                + seat.getRestrictionUnlockAt()
            );
        }
    }
}
