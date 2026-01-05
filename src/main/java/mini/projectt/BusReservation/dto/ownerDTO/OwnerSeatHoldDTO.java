package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OwnerSeatHoldDTO {
    private Long bookingId;
    private String seatNumber;
    private String userEmail;
    private String holdExpiry;
}

