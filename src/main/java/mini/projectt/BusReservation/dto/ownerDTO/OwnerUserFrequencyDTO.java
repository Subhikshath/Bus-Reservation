package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
@Data
@AllArgsConstructor
public class OwnerUserFrequencyDTO {
    private Long userId;
    private long bookingCount;
}
