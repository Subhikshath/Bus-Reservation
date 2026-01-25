package mini.projectt.BusReservation.service.userService;

import mini.projectt.BusReservation.dto.RegisterUserDTO;
import mini.projectt.BusReservation.dto.UpdateUserProfileDTO;
import mini.projectt.BusReservation.dto.adminDTO.RegisterAdminDTO;
import mini.projectt.BusReservation.model.auth.OtpVerification;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.OtpRepository;
import mini.projectt.BusReservation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 🔹 Save new user
  public User registerUser(RegisterUserDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail().toLowerCase())) {
            throw new RuntimeException("❌ Email already exists!");
        }

        User user = new User();
        user.setEmail(dto.getEmail().toLowerCase());
        user.setPassword(passwordEncoder.encode(dto.getPassword())); // ✅ SAFE
        user.setRole("ROLE_USER");                                  // ✅ DEFAULT
        user.setName(dto.getName());
        user.setPhone(dto.getPhone());
        user.setAge(dto.getAge());
        user.setGender(dto.getGender());
        user.setSecondaryEmail(dto.getSecondaryEmail());
        user.setSecondaryPhone(dto.getSecondaryPhone());

        return userRepository.save(user);
    }


    public User registerAdmin(RegisterAdminDTO dto) {

    if (userRepository.existsByEmail(dto.getEmail().toLowerCase())) {
        throw new RuntimeException("❌ Email already exists!");
    }

    User admin = new User();
    admin.setEmail(dto.getEmail().toLowerCase());
    admin.setPassword(passwordEncoder.encode(dto.getPassword()));
    admin.setRole("ROLE_ADMIN"); // 🔥 enforced here
    admin.setName(dto.getName());
    admin.setPhone(dto.getPhone());
    admin.setAge(dto.getAge());
    admin.setGender(dto.getGender());

    return userRepository.save(admin);
}


    // 🔹 Find user by email
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // 🔹 Find user by ID
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    // ✅ Update only own details safely (name, phone, password)
    public User updateUser(String email, User updatedUser) {
        return userRepository.findByEmail(email).map(user -> {
            if (updatedUser.getName() != null && !updatedUser.getName().isBlank()) {
                user.setName(updatedUser.getName());
            }
            if (updatedUser.getPhone() != null && !updatedUser.getPhone().isBlank()) {
                user.setPhone(updatedUser.getPhone());
            }
            if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
                user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
            }
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("❌ User not found!"));
    }

    // 🔹 Delete user (Admin only)
    public String deleteUser(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return "❌ User not found!";
        }
        userRepository.deleteById(id);
        return "✅ User removed successfully!";
    }

    // 🔹 Delete own account (User)
    @Autowired
    private BookingRepository bookingRepository;

    public void deleteOwnAccount(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("❌ User not found!"));

        // Cancel or delete all bookings first
        bookingRepository.deleteAll(bookingRepository.findByUser(user));

        userRepository.delete(user);
    }

    // 🔹 Get logged-in user's details
    public User getOwnDetails(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("❌ User not found!"));
    }

    public String logoutUser(String email) {
        // In JWT auth, you cannot invalidate token server-side unless you use a blacklist.
        // Here we just inform the client to delete token.
        if (userRepository.findByEmail(email).isEmpty()) {
            throw new RuntimeException("User not found");
        }
        return "✅ " + email + " logged out successfully. Please clear token on client side.";
    }

    // UserService.java
    public User changePassword(String email, String oldPassword, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ Verify old password
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Old password is incorrect!");
        }

        // ✅ Set new password
        user.setPassword(passwordEncoder.encode(newPassword));
        return userRepository.save(user);
    }


    public User updateUserProfile(String email, UpdateUserProfileDTO dto) {

    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("❌ User not found"));

    if (dto.getName() != null && !dto.getName().isBlank()) {
        user.setName(dto.getName());
    }

    if (dto.getPhone() != null && !dto.getPhone().isBlank()) {
        user.setPhone(dto.getPhone());
    }

    if (dto.getSecondaryEmail() != null && !dto.getSecondaryEmail().isBlank()) {
        user.setSecondaryEmail(dto.getSecondaryEmail());
    }

    if (dto.getSecondaryPhone() != null && !dto.getSecondaryPhone().isBlank()) {
        user.setSecondaryPhone(dto.getSecondaryPhone());
    }

    return userRepository.save(user);
}





}
