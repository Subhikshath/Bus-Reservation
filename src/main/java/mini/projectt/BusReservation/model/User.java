package mini.projectt.BusReservation.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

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
    private String password;
    @Column(nullable = false)
    private String role;
}
