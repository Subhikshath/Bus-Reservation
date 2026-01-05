package mini.projectt.BusReservation.dto.ownerDTO;

import java.time.LocalDate;

public record BusFullResponseDTO(
        Long busId,
        String busNo,
        String busName,
        String busType,
        String seatType,
        String layout,
        int totalSeats,

        // ===== FEATURES =====
        boolean wifi,
        boolean chargingPoint,
        boolean blanket,
        boolean waterBottle,
        boolean cctv,
        boolean gps,
        boolean emergencyExit,

        // ===== COMPLIANCE =====
        String rcNumber,
        String insuranceNumber,
        LocalDate insuranceExpiry,
        String permitType,
        LocalDate permitExpiry,
        boolean pollutionCertificate
) {}
