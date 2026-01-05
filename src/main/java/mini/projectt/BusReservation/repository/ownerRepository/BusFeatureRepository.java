package mini.projectt.BusReservation.repository.ownerRepository;

import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.bus.BusFeature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BusFeatureRepository extends JpaRepository<BusFeature, Long> {

    // 🔹 Get features by bus
    Optional<BusFeature> findByBus(Bus bus);

    // 🔹 Check if features already exist for a bus
    boolean existsByBus(Bus bus);

    // 🔹 Delete features when bus is deleted
    void deleteByBus(Bus bus);
}
