package mini.projectt.BusReservation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterUserDTO {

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

    @Email
    private String secondaryEmail;

    @Pattern(regexp = "^[0-9]{10}$")
    private String secondaryPhone;
}
