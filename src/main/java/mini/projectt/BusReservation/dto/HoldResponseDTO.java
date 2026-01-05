package mini.projectt.BusReservation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class HoldResponseDTO {

    private String bookingCode;      // Single code for multiple seats
    private double totalPrice;
    private List<SeatDetailDTO> seats; // Seat-wise details
}
