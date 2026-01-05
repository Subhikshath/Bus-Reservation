package mini.projectt.BusReservation.controller.adminController;

import jakarta.validation.Valid;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.security.JwtUtil;
import mini.projectt.BusReservation.service.userService.UserService;
import mini.projectt.BusReservation.dto.LoginRequestDTO;
import mini.projectt.BusReservation.dto.RegisterUserDTO;
import mini.projectt.BusReservation.dto.adminDTO.RegisterAdminDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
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

   @PostMapping("/register")
public ResponseEntity<String> registerUser(
        @Valid @RequestBody RegisterUserDTO dto) {

    userService.registerUser(dto);
    return ResponseEntity.status(HttpStatus.CREATED)
            .body("User registered successfully!");
}


 @PostMapping("/register-admin")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public ResponseEntity<String> registerAdmin(
        @Valid @RequestBody RegisterAdminDTO dto) {

    userService.registerAdmin(dto);
    return ResponseEntity.status(HttpStatus.CREATED)
            .body("Admin registered successfully!");
}



    
@PostMapping("/login")
public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequestDTO loginRequest) {

    String email = loginRequest.getEmail().toLowerCase();

    User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("User not registered"));

    if (!passwordEncoder.matches(
            loginRequest.getPassword(),
            user.getPassword())) {
        throw new RuntimeException("Invalid credentials");
    }

    String token = jwtUtil.generateToken(
            user.getEmail(),
            user.getRole()
    );

    return ResponseEntity.ok(Map.of(
            "message", "Login successful",
            "token", token,
            "role", user.getRole()
    ));
}




}
