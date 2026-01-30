package mini.projectt.BusReservation.controller.auth;

import jakarta.validation.Valid;
import mini.projectt.BusReservation.dto.LoginRequestDTO;
import mini.projectt.BusReservation.dto.RegisterUserDTO;
import mini.projectt.BusReservation.dto.adminDTO.RegisterAdminDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.security.JwtUtil;
import mini.projectt.BusReservation.service.authService.AuthService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /* ================= EMAIL OTP REGISTRATION ================= */

    @PostMapping("/email/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> req) {
        authService.sendRegisterOtp(req.get("email"));
        return ResponseEntity.ok(Map.of("message", "OTP sent to email"));
    }

    @PostMapping("/email/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> req) {
        authService.verifyRegisterOtp(req.get("email"), req.get("otp"));
        return ResponseEntity.ok(Map.of("message", "Email verified"));
    }

    @PostMapping("/register")
    public ResponseEntity<?> completeRegistration(
            @Valid @RequestBody RegisterUserDTO dto) {

        authService.completeRegistration(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "User registered successfully"));
    }

    /* ================= LOGIN ================= */

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO dto) {

        User user = userRepository.findByEmail(dto.getEmail().toLowerCase())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isEmailVerified()) {
            throw new RuntimeException("Email not verified");
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

        return ResponseEntity.ok(
                Map.of("token", token, "role", user.getRole())
        );
    }

    /* ================= ADMIN ================= */

    @PostMapping("/register-admin")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> registerAdmin(
            @Valid @RequestBody RegisterAdminDTO dto) {

        authService.registerAdmin(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Admin registered successfully"));
    }

    /* ================= AUTH UTIL ================= */

    @PostMapping("/logout")
    public ResponseEntity<?> logout(Principal principal) {
        return ResponseEntity.ok(
                Map.of("message", authService.logoutUser(principal.getName()))
        );
    }
}
