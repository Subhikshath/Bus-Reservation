package mini.projectt.BusReservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import mini.projectt.BusReservation.model.seat.SeatChangeHistory;

import java.util.List;

public interface SeatChangeHistoryRepository
        extends JpaRepository<SeatChangeHistory, Long> {

    List<SeatChangeHistory> findByUserId(Long userId);

    List<SeatChangeHistory> findByBookingCode(String bookingCode);
}
