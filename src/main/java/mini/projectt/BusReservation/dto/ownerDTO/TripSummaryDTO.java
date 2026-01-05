package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TripSummaryDTO {
    private Long id;
    private String source;
    private String destination;
    private String departureTime;
    private String arrivalTime;
}
