package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OwnerEarningsDTO {
    private double confirmedRevenue;
    private double cancelledLoss;
}
