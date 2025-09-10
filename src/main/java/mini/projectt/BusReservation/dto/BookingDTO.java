package mini.projectt.BusReservation.dto;

import lombok.Data;

import java.util.List;

@Data
public class BookingDTO {
    private String userEmail;  // The logged-in user email
    private Long busId;        // The bus to book
    private List<String> seatNumbers; // Multiple seat numbers
}