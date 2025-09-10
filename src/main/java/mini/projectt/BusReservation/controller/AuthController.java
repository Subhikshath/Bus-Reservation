package mini.projectt.BusReservation.controller;

import jakarta.validation.Valid;
import mini.projectt.BusReservation.model.User;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.service.UserService;
import mini.projectt.BusReservation.jwt.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // ✅ User Registration
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody User user) {

        // ✅ Validation happens first (before this method body runs)

        // Force lowercase after validation succeeds
        user.setEmail(user.getEmail().toLowerCase());

        // Check if email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already exists!");
        }

        // Encrypt password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Default role = ROLE_USER
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("ROLE_USER");
        }

        userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully!");
    }


    // ✅ Admin Registration (only ADMINs can create new admins)
    @PostMapping("/register-admin")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> registerAdmin(@Valid @RequestBody User user) {
        // Force lowercase emails
        user.setEmail(user.getEmail().toLowerCase());

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already exists!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_ADMIN");

        userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body("Admin registered successfully!");
    }

    // ✅ Login
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody User loginRequest) {
        // Force lowercase email before lookup
        String email = loginRequest.getEmail().toLowerCase();

        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not registered!");
        }

        User user = userOptional.get();

        // Validate password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials!");
        }

        // Generate JWT token with email + role
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

        return ResponseEntity.ok().body(
                java.util.Map.of(
                        "message", "Login successful",
                        "token", token,
                        "role", user.getRole()
                )
        );
    }
}
