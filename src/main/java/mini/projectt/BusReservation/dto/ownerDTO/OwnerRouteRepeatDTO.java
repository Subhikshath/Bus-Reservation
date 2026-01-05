package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
@Data
@AllArgsConstructor
public class OwnerRouteRepeatDTO {
    private String route;
    private long repeatBookings;
}
