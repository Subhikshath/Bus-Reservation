package mini.projectt.BusReservation.dto.adminDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import mini.projectt.BusReservation.dto.SeatDetailDTO;

import java.util.List;

@Data
@AllArgsConstructor
public class CancelResponseDTO {

    private String bookingCode;
    private List<SeatDetailDTO> cancelledSeats; // Seat-wise details
    private double refundAmount;
}
