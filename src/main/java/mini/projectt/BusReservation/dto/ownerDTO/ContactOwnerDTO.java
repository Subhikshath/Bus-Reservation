package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.Data;

@Data
public class ContactOwnerDTO {
    private Long busId;
    private String subject;
    private String message;
}
