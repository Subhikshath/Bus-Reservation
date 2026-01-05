package mini.projectt.BusReservation.dto.adminDTO;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterAdminDTO {

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String name;

    @NotBlank
    @Pattern(regexp = "^[0-9]{10}$")
    private String phone;

    @NotNull
    private Integer age;

    @NotBlank
    private String gender;
}
