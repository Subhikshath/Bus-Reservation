package mini.projectt.BusReservation.dto.ownerDTO;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OwnerAlertDTO {
    private Long id;
    private String type;
    private String status;
    private LocalDateTime createdAt;
}

