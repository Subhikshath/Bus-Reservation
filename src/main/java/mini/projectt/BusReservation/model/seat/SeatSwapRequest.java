package mini.projectt.BusReservation.model.seat;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import mini.projectt.BusReservation.enums.SeatSwapStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "seat_swap_requests")
@Getter
@Setter
public class SeatSwapRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ---------------- Requester ----------------
    private Long requesterUserId;
    private String requesterUserName;
    private String requesterSeatNumber;
    private String requesterBookingCode;

    // ---------------- Target ----------------
    private Long targetUserId;
    private String targetUserName;
    private String targetSeatNumber;
    private String targetBookingCode;

    // ---------------- Trip / Bus ----------------
    private Long tripId;
    private String source;
    private String destination;
    private LocalDate travelDate;

    private Long busId;
    private String busName;

    // ---------------- Meta ----------------
    @Column(length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    private SeatSwapStatus status;

    private LocalDateTime requestedAt;
    private LocalDateTime respondedAt;
}
