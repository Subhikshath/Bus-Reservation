package mini.projectt.BusReservation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import mini.projectt.BusReservation.model.bus.BusImage;

public interface BusImageRepository
        extends JpaRepository<BusImage, Long> {

            List<BusImage> findByBusId(Long busId);
}