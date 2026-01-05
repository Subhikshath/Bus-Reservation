package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OwnerOccupancyDTO {
    private Long tripId;
    private int totalSeats;
    private long confirmed;
    private long cancelled;
    private double occupancyPercentage;
}
