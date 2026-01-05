package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BusSummaryDTO {
    private Long id;
    private String busNumber;
    private String busType;
    private boolean active;
}
