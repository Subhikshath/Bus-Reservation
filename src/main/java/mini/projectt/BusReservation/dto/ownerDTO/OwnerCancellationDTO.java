package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OwnerCancellationDTO {
    private Long bookingId;
    private String userEmail;
    private String seatNumber;
    private String cancelReason;
    private String cancelledAt;
}
