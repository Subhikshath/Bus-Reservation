package mini.projectt.BusReservation.dto.ownerDTO;

import java.time.LocalDate;
import java.util.List;

public record BusRequestDTO(
        String busNo,
        String busName,
        String busType,
        String seatType,
        String layout,
        int totalSeats,

         List<String> genderRestrictedSeats, // ["1A","1B"]
         
        // Features
        boolean wifi,
        boolean chargingPoint,
        boolean blanket,
        boolean waterBottle,
        boolean cctv,
        boolean gps,
        boolean emergencyExit,

        // Compliance
        String rcNumber,
        String insuranceNumber,
        String permitType,
        LocalDate insuranceExpiry,
        LocalDate permitExpiry,
        boolean pollutionCertificate
) {}
