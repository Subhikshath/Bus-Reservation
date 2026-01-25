package mini.projectt.BusReservation.dto.seat;

import lombok.Data;

@Data
public class SeatSwapRequestDTO {

    private String requesterBookingCode;
    private String requesterSeatNumber;

    private String targetBookingCode;
    private String targetSeatNumber;

    private String reason;
}
