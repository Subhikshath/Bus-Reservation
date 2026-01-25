package mini.projectt.BusReservation.dto.search;

import java.time.LocalTime;

public record TripSearchResponseDTO(
        Long tripId,
        String busName,
        String busType,
        String seatType,
        String source,
        String destination,
        LocalTime departureTime,
        double price,
        String frontImageUrl   // 🔥 ONLY FRONT IMAGE
) {}
