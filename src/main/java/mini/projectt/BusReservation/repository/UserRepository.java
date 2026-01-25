package mini.projectt.BusReservation.repository;

import mini.projectt.BusReservation.model.auth.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByPhone(String phone); // ✅ REQUIRED FOR OTP

    boolean existsByEmail(String email);

    Optional<User> findFirstByRole(String role);
}
