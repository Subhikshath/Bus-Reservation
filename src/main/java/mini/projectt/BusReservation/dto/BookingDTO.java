package mini.projectt.BusReservation.dto;

import lombok.Data;

import java.util.List;

@Data
public class BookingDTO {

    private Long tripId;                // Trip ID to book seats on
    private List<String> seatNumbers;   // Seats to book
}
