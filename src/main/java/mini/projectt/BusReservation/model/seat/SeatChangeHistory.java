package mini.projectt.BusReservation.model.seat;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "seat_change_history")
public class SeatChangeHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bookingCode;

    private Long userId;
    private String userName;

    private Long busId;
    private String busName;

    private Long tripId;
    private String source;
    private String destination;

    private LocalDate travelDate;

    private String oldSeatNumber;
    private String newSeatNumber;

    private LocalDateTime changedAt;

    private String status; // SUCCESS / FAILED

    // getters & setters
}
