package mini.projectt.BusReservation.dto.userDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDashboardAnalyticsDTO {
    private long trips;
    private long tickets;
    private double totalSpent;
}
