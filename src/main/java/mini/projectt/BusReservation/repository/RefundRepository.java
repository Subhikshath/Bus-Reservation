package mini.projectt.BusReservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import mini.projectt.BusReservation.model.payment.Refund;

public interface RefundRepository extends JpaRepository<Refund, Long> {
}
