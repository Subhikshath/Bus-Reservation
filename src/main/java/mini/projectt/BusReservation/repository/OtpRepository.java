package mini.projectt.BusReservation.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import mini.projectt.BusReservation.model.auth.OtpVerification;

public interface OtpRepository
        extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification> findTopByPhoneAndOtpAndVerifiedFalseOrderByIdDesc(
            String phone,
            String otp
    );

    Optional<OtpVerification>
    findTopByPhoneAndVerifiedFalseOrderByIdDesc(String phone);
}
