package mini.projectt.BusReservation.repository;

import mini.projectt.BusReservation.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    // ✅ Get all seats for a bus
    List<Seat> findByBusId(Long busId);

    // ✅ Get specific seats in a bus (seatNumber like "S1", "S2"...)
    List<Seat> findByBusIdAndSeatNumberIn(Long busId, List<String> seatNumbers);

    // ✅ Get one specific seat in a bus
    Optional<Seat> findBySeatNumberAndBusId(String seatNumber, Long busId);
}
