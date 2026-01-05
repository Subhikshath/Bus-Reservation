package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OwnerBusDTO {
    private Long busId;
    private String busName;
    private boolean active;
    private long totalTrips;
    private double revenue;
    private double avgOccupancy;
}
