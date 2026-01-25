package mini.projectt.BusReservation.service.userService;

import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mini.projectt.BusReservation.model.auth.OtpVerification;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.OtpRepository;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.security.JwtUtil;

@Service
@Transactional
public class OtpService {

    private final OtpRepository otpRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public OtpService(
            OtpRepository otpRepository,
            UserRepository userRepository,
            JwtUtil jwtUtil,
            PasswordEncoder passwordEncoder
    ) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    // ================= SEND OTP =================
    public void sendOtp(String phone) {

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() ->
                        new RuntimeException("User not found with phone"));

        // 1️⃣ Generate OTP
        String otp = String.valueOf(
                new Random().nextInt(900000) + 100000
        );

        // 2️⃣ HASH OTP (SECURE)
        String hashedOtp = passwordEncoder.encode(otp);

        // 3️⃣ Save HASHED OTP
        OtpVerification otpEntity = new OtpVerification();
        otpEntity.setPhone(phone);
        otpEntity.setOtp(hashedOtp);
        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        otpEntity.setVerified(false);

        otpRepository.save(otpEntity);

        // 🔹 For dev (remove in prod)
        System.out.println("OTP for " + phone + " = " + otp);
    }

    // ================= VERIFY OTP =================
    public String verifyOtp(String phone, String inputOtp) {

        OtpVerification otpEntity =
                otpRepository
                        .findTopByPhoneAndVerifiedFalseOrderByIdDesc(phone)
                        .orElseThrow(() ->
                                new RuntimeException("OTP not found"));

        // 1️⃣ Check expiry
        if (otpEntity.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }

        // 2️⃣ MATCH OTP USING BCRYPT
        if (!passwordEncoder.matches(inputOtp, otpEntity.getOtp())) {
            throw new RuntimeException("Invalid OTP");
        }

        // 3️⃣ Mark OTP as used
        otpEntity.setVerified(true);
        otpRepository.save(otpEntity);

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // 4️⃣ Generate JWT
        return jwtUtil.generateToken(
                user.getEmail(),
                user.getRole()
        );
    }
}




// @Autowired
// private SmsService smsService;

// public void sendOtp(String phone) {

//     User user = userRepository.findByPhone(phone)
//             .orElseThrow(() ->
//                     new RuntimeException("User not found"));

//     // 1️⃣ Generate OTP
//     String otp = String.valueOf(
//             new Random().nextInt(900000) + 100000
//     );

//     // 2️⃣ Hash OTP
//     String hashedOtp = passwordEncoder.encode(otp);

//     // 3️⃣ Save hashed OTP
//     OtpVerification otpEntity = new OtpVerification();
//     otpEntity.setPhone(phone);
//     otpEntity.setOtp(hashedOtp);
//     otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));
//     otpEntity.setVerified(false);

//     otpRepository.save(otpEntity);

//     // 4️⃣ SEND OTP TO REAL PHONE 📲
//     smsService.sendOtp(phone, otp);
// }
