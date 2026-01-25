package mini.projectt.BusReservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import mini.projectt.BusReservation.model.payment.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
