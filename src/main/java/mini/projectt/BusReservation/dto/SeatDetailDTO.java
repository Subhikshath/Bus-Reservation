package mini.projectt.BusReservation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SeatDetailDTO {

    private String seatNumber;     // Seat number
    private String seatPosition;   // WINDOW, MIDDLE, AISLE
    private String seatLevel;      // LOWER, UPPER
    private String seatType;       // SEATER, SLEEPER, SEMI_SLEEPER
    private double price;          // Seat price
    private String status;         // AVAILABLE, HELD, BOOKED
    private String passengerGender; // Optional: if booked
    private String holdGender;      // Optional: if held for gender
}
