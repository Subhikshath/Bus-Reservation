package mini.projectt.BusReservation.dto.userDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserSpendingDTO {
    private double totalSpent;
    private double averageTicketPrice;
    private long totalTickets;
}
