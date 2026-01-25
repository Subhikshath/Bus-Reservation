package mini.projectt.BusReservation.model.payment;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import mini.projectt.BusReservation.enums.PaymentStatus;


@Data
@Entity
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long tripId;

    private Double amount;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    private String transactionId;

    private LocalDateTime createdAt;

    // getters & setters
}

