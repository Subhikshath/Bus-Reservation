package mini.projectt.BusReservation.model.bus;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;
import mini.projectt.BusReservation.enums.GenderRestriction;
import mini.projectt.BusReservation.model.trip.Trip;





@Entity
public class SeatZone {

    @Id @GeneratedValue
    private Long id;

    @ManyToOne
    private Trip trip;

    @Enumerated(EnumType.STRING)
    private GenderRestriction genderRestriction; // FEMALE / NONE

    private boolean active;
    private LocalDateTime autoReleaseTime;
}
