package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OwnerBookingDTO {
    private Long bookingId;
    private String userEmail;
    private String busNumber;
    private String source;
    private String destination;
    private double amount;
    private String status;
}

