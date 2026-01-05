package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CancelReasonStatsDTO {
    private String reason;
    private long count;
}
