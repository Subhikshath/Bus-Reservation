package mini.projectt.BusReservation.model.auth;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import mini.projectt.BusReservation.model.booking.Bookings;

import java.util.List;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Pattern(
        regexp = "^[a-z0-9._%+-]+@gmail\\.com$",
        message = "Please enter a valid Gmail address (only lowercase allowed)"
    )
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "Password is required")
    @JsonIgnore // ✅ NEVER expose password
    private String password;

    @Column(nullable = false)
    private String role; // ROLE_USER / ROLE_ADMIN / ROLE_OWNER

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    private String phone;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false)
    private String gender;

    // 🔥 CRITICAL FIX — prevents LazyInitializationException
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Bookings> bookings;

    @Column(unique = true)
    @Email(message = "Invalid secondary email format")
    private String secondaryEmail;

    @Pattern(regexp = "^[0-9]{10}$", message = "Secondary phone must be 10 digits")
    private String secondaryPhone;
}
