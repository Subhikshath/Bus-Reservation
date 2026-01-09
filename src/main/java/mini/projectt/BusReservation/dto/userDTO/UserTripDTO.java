package mini.projectt.BusReservation.dto.userDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class UserTripDTO {
    private String bookingCode;
    private String source;
    private String destination;
    private LocalDate travelDate;
    private String seatNumber;
    private double price;
    private String status;
}
