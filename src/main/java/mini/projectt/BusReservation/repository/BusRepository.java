package mini.projectt.BusReservation.repository;

import mini.projectt.BusReservation.model.Bus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusRepository extends JpaRepository<Bus, Long> {
}
