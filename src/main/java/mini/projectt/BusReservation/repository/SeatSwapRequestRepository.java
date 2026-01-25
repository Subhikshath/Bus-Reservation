package mini.projectt.BusReservation.repository;

import mini.projectt.BusReservation.model.seat.SeatSwapRequest;
import mini.projectt.BusReservation.enums.SeatSwapStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatSwapRequestRepository
        extends JpaRepository<SeatSwapRequest, Long> {

    // Requests RECEIVED by user
    List<SeatSwapRequest> findByTargetUserId(Long targetUserId);

    // Requests SENT by user
    List<SeatSwapRequest> findByRequesterUserId(Long requesterUserId);

    // Reject other pending requests automatically
    List<SeatSwapRequest> findByTargetUserIdAndStatus(
            Long targetUserId,
            SeatSwapStatus status
    );
}
