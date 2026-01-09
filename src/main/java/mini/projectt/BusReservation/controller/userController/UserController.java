package mini.projectt.BusReservation.controller.userController;

import mini.projectt.BusReservation.dto.ChangePasswordRequestDTO;
import mini.projectt.BusReservation.dto.UpdateUserProfileDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.service.userService.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userService;

    // ✅ Register new user
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("❌ Email already registered");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);
        return ResponseEntity.ok(savedUser);
    }

    // ✅ Login
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody User user) {
        return userRepository.findByEmail(user.getEmail())
                .filter(u -> passwordEncoder.matches(user.getPassword(), u.getPassword()))
                .map(u -> ResponseEntity.ok("✅ Login Successful"))
                .orElse(ResponseEntity.status(401).body("❌ Invalid Credentials"));
    }

    // ✅ Get all users (Admin only)
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ✅ Get logged-in user's own details
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me/own-details")
    public ResponseEntity<User> getOwnDetails(Authentication auth) {
        String email = auth.getName(); // from JWT
        User user = userService.getOwnDetails(email);
        return ResponseEntity.ok(user);
    }

    // ✅ Update logged-in user's own details
    // @PreAuthorize("isAuthenticated()")
    // @PatchMapping("/me")
    // public ResponseEntity<User> updateOwnDetails(Authentication auth,
    //                                              @RequestBody User updatedUser) {
    //     String email = auth.getName(); // from JWT
    //     User savedUser = userService.updateUser(email, updatedUser);
    //     return ResponseEntity.ok(savedUser);
    // }

    // ✅ Delete own account
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/me")
    public ResponseEntity<String> deleteOwnAccount(Authentication auth) {
        String email = auth.getName(); // from JWT
        userService.deleteOwnAccount(email);
        return ResponseEntity.ok("✅ Your account has been deleted.");
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/logout")
    public ResponseEntity<String> logout(Authentication auth) {
        String email = auth.getName(); // from JWT
        String message = userService.logoutUser(email);
        return ResponseEntity.ok(message);
    }

    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/me/change-password")
    public ResponseEntity<?> changePassword(Authentication auth,
                                            @RequestBody ChangePasswordRequestDTO request) {
        try {
            String email = auth.getName(); // Get logged-in user's email
            User updatedUser = userService.changePassword(email, request.getOldPassword(), request.getNewPassword());
            return ResponseEntity.ok("✅ Password changed successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("❌ " + e.getMessage());
        }
    }



    @PreAuthorize("isAuthenticated()")
@PatchMapping("/me/update-profile")
public ResponseEntity<User> updateOwnDetails(
        Authentication auth,
        @RequestBody UpdateUserProfileDTO dto) {

    String email = auth.getName();
    User updatedUser = userService.updateUserProfile(email, dto);
    return ResponseEntity.ok(updatedUser);
}




}
