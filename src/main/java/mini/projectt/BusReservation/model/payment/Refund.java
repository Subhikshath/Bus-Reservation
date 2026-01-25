package mini.projectt.BusReservation.model.payment;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import mini.projectt.BusReservation.enums.RefundStatus;
import mini.projectt.BusReservation.model.booking.Bookings;

@Data
@Entity
@Table(name = "refunds")
public class Refund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bookingCode;

    private double amount;

    @Column(unique = true)
    private String refundTransactionId;

    private LocalDateTime refundedAt;

    @Enumerated(EnumType.STRING)
    private RefundStatus status;

    // 🔥 NEW RELATION
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Bookings booking;

    // getters & setters
}
