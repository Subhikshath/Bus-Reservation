package mini.projectt.BusReservation.controller.userController;

import mini.projectt.BusReservation.dto.ChangePasswordRequestDTO;
import mini.projectt.BusReservation.dto.UpdateUserProfileDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.service.authService.AuthService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService authService;

    /* ================= ADMIN ================= */

    // Admin → get all users
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /* ================= USER SELF ================= */

    // Get own details
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<User> getOwnDetails(Authentication auth) {
        return ResponseEntity.ok(
                authService.getOwnDetails(auth.getName())
        );
    }

    // Update own profile
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/me")
    public ResponseEntity<User> updateProfile(
            Authentication auth,
            @RequestBody UpdateUserProfileDTO dto) {

        User updatedUser = authService.updateUserProfile(auth.getName(), dto);
        return ResponseEntity.ok(updatedUser);
    }

    // Change password
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/me/change-password")
    public ResponseEntity<?> changePassword(
            Authentication auth,
            @RequestBody ChangePasswordRequestDTO request) {

        authService.changePassword(
                auth.getName(),
                request.getOldPassword(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                Map.of("message", "Password changed successfully")
        );
    }

    // Delete own account
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/me")
    public ResponseEntity<?> deleteOwnAccount(Authentication auth) {

        authService.deleteOwnAccount(auth.getName());
        return ResponseEntity.ok(
                Map.of("message", "Account deleted successfully")
        );
    }
}
