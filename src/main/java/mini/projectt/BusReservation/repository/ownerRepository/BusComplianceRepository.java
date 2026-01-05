package mini.projectt.BusReservation.repository.ownerRepository;

import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.bus.BusCompliance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BusComplianceRepository extends JpaRepository<BusCompliance, Long> {

    // 🔹 Get compliance by bus
    Optional<BusCompliance> findByBus(Bus bus);
Optional<BusCompliance> findByBus_Id(Long busId);
    // 🔹 Check if compliance already exists for a bus
    boolean existsByBus(Bus bus);

    // 🔹 Delete compliance when bus is deleted
    void deleteByBus(Bus bus);
}
