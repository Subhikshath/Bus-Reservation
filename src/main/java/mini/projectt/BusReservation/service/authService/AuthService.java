package mini.projectt.BusReservation.service.authService;

import mini.projectt.BusReservation.dto.RegisterUserDTO;
import mini.projectt.BusReservation.dto.UpdateUserProfileDTO;
import mini.projectt.BusReservation.dto.adminDTO.RegisterAdminDTO;
import mini.projectt.BusReservation.model.auth.EmailOtp;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.EmailOtpRepository;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.service.authService.EmailService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailOtpRepository emailOtpRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private BookingRepository bookingRepository;

    /* =====================================================
       🔐 EMAIL OTP REGISTRATION
       ===================================================== */

    // 1️⃣ Send OTP
    public void sendRegisterOtp(String email) {

        email = email.toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        emailOtpRepository.deleteByEmail(email);

        String otp = String.valueOf(100000 + new Random().nextInt(900000));

        EmailOtp emailOtp = new EmailOtp();
        emailOtp.setEmail(email);
        emailOtp.setOtp(otp);
        emailOtp.setExpiry(LocalDateTime.now().plusMinutes(5));
        emailOtp.setUsed(false);

        emailOtpRepository.save(emailOtp);
        emailService.sendOtp(email, otp);
    }

    // 2️⃣ Verify OTP
    public void verifyRegisterOtp(String email, String otp) {

        EmailOtp emailOtp = emailOtpRepository
                .findByEmailAndOtpAndUsedFalse(email.toLowerCase(), otp)
                .orElseThrow(() -> new RuntimeException("Invalid OTP"));

        if (emailOtp.getExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }

        emailOtp.setUsed(true);
        emailOtpRepository.save(emailOtp);

        User user = new User();
        user.setEmail(email.toLowerCase());
        user.setRole("ROLE_USER");
        user.setEmailVerified(true);

        userRepository.save(user);
    }

    // 3️⃣ Complete registration
    public User completeRegistration(RegisterUserDTO dto) {

        User user = userRepository.findByEmail(dto.getEmail().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Email not verified"));

        if (!user.isEmailVerified()) {
            throw new RuntimeException("Email not verified");
        }

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setPhone(dto.getPhone());
        user.setAge(dto.getAge());
        user.setGender(dto.getGender());
        user.setSecondaryEmail(dto.getSecondaryEmail());
        user.setSecondaryPhone(dto.getSecondaryPhone());

        return userRepository.save(user);
    }

    /* =====================================================
       👑 ADMIN REGISTRATION
       ===================================================== */

    public User registerAdmin(RegisterAdminDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail().toLowerCase())) {
            throw new RuntimeException("Email already exists");
        }

        User admin = new User();
        admin.setEmail(dto.getEmail().toLowerCase());
        admin.setPassword(passwordEncoder.encode(dto.getPassword()));
        admin.setRole("ROLE_ADMIN");
        admin.setName(dto.getName());
        admin.setPhone(dto.getPhone());
        admin.setAge(dto.getAge());
        admin.setGender(dto.getGender());
        admin.setEmailVerified(true);

        return userRepository.save(admin);
    }

    /* =====================================================
       🔍 USER FETCH
       ===================================================== */

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /* =====================================================
       ✏️ UPDATE & PASSWORD
       ===================================================== */

    public User updateUser(String email, User updatedUser) {
        return userRepository.findByEmail(email)
                .map(user -> {
                    if (updatedUser.getName() != null)
                        user.setName(updatedUser.getName());
                    if (updatedUser.getPhone() != null)
                        user.setPhone(updatedUser.getPhone());
                    if (updatedUser.getPassword() != null)
                        user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
                    return userRepository.save(user);
                })
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User changePassword(String email, String oldPassword, String newPassword) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Old password incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        return userRepository.save(user);
    }

    public User updateUserProfile(String email, UpdateUserProfileDTO dto) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (dto.getName() != null) user.setName(dto.getName());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getSecondaryEmail() != null) user.setSecondaryEmail(dto.getSecondaryEmail());
        if (dto.getSecondaryPhone() != null) user.setSecondaryPhone(dto.getSecondaryPhone());

        return userRepository.save(user);
    }

    /* =====================================================
       ❌ DELETE & LOGOUT
       ===================================================== */

    public String deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userRepository.delete(user);
        return "User deleted successfully";
    }

    public void deleteOwnAccount(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        bookingRepository.deleteAll(bookingRepository.findByUser(user));
        userRepository.delete(user);
    }

    public User getOwnDetails(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public String logoutUser(String email) {
        return "Logged out successfully. Clear token on client side.";
    }
}
