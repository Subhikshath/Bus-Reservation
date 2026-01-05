package mini.projectt.BusReservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import mini.projectt.BusReservation.model.bus.BusSeat;

import java.util.List;

@Repository
public interface BusSeatRepository extends JpaRepository<BusSeat, Long> {

    // ✅ Get all seats for a bus
    List<BusSeat> findByBus_Id(Long busId);

    // ✅ Find specific seat
    BusSeat findByBus_IdAndSeatNumber(Long busId, String seatNumber);

    // ✅ Check existence
    boolean existsByBus_IdAndSeatNumber(Long busId, String seatNumber);

    // ✅ DELETE ALL SEATS OF A BUS (FIXED)
    void deleteAllByBus_Id(Long busId);
}
