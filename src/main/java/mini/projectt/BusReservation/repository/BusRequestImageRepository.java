package mini.projectt.BusReservation.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import mini.projectt.BusReservation.model.bus.BusRequest;
import mini.projectt.BusReservation.model.bus.BusRequestImage;

public interface BusRequestImageRepository
        extends JpaRepository<BusRequestImage, Long> {

    // 🔹 Get all images for a bus request (Admin preview)
    List<BusRequestImage> findByBusRequest(BusRequest busRequest);

    // 🔹 Get image by angle (FRONT, BACK, LEFT, RIGHT)
    Optional<BusRequestImage> findByBusRequestAndAngle(
            BusRequest busRequest,
            String angle
    );

    // 🔹 Check if an image already exists for an angle
    boolean existsByBusRequestAndAngle(
            BusRequest busRequest,
            String angle
    );

    // 🔹 Delete all images when request is rejected (cleanup)
    void deleteByBusRequest(BusRequest busRequest);
}
