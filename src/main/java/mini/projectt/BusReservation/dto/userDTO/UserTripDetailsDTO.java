package mini.projectt.BusReservation.dto.userDTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserTripDetailsDTO {

    private String bookingCode;
    private LocalDate bookingDate;
    private String status;

    private TripDTO trip;
    private BusDTO bus;

    private List<SeatDTO> seats;
    private double totalAmount;

    @Data
    @AllArgsConstructor
    public static class TripDTO {
        private String from;
        private String to;
        private LocalDate travelDate;
        private LocalTime departureTime;
        private LocalTime arrivalTime;
    }

    @Data
    @AllArgsConstructor
    public static class BusDTO {
        private String busName;
        private String busType;
        private String busNumber;
    }

    @Data
    @AllArgsConstructor
    public static class SeatDTO {
        private String seatNumber;
        private double price;
        private String passengerGender;
    }
}
