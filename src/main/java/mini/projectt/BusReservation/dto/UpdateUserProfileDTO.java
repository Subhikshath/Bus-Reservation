package mini.projectt.BusReservation.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateUserProfileDTO {

    private String name;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    private String phone;

    private String secondaryEmail;

    @Pattern(regexp = "^[0-9]{10}$", message = "Secondary phone must be 10 digits")
    private String secondaryPhone;
}
