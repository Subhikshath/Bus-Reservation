package mini.projectt.BusReservation.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import mini.projectt.BusReservation.model.auth.EmailOtp;

public interface EmailOtpRepository extends JpaRepository<EmailOtp, Long> {

    Optional<EmailOtp>
    findByEmailAndOtpAndUsedFalse(String email, String otp);

    void deleteByEmail(String email);
}
