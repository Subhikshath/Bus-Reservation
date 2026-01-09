package mini.projectt.BusReservation.repository;

import mini.projectt.BusReservation.model.user.UserTripVisibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTripVisibilityRepository
        extends JpaRepository<UserTripVisibility, Long> {

    Optional<UserTripVisibility> findByUserIdAndBookingCode(Long userId, String bookingCode);

    List<UserTripVisibility> findByUserIdAndDeletedTrue(Long userId);
}
