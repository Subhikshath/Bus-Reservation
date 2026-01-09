package mini.projectt.BusReservation.dto.userDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDashboardOverviewDTO {
    private long totalTrips;
    private long totalTickets;
    private double totalSpent;
    private long totalCancellations;
}
