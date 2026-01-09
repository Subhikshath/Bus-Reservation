package mini.projectt.BusReservation.dto.userDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserAnalyticsDTO {
    private long totalTrips;
    private long totalTickets;
    private long totalCancellations;
}
