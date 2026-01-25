package mini.projectt.BusReservation.dto.trip;

import java.time.LocalTime;
import java.util.List;

public record TripDetailsResponseDTO(

        Long tripId,

        // Bus info
        String busName,
        String busType,
        String seatType,
        int totalSeats,

        // Route info
        String source,
        String destination,
        LocalTime departureTime,
        double price,

        // Images
        List<String> imageUrls,

        // Amenities
        boolean wifi,
        boolean chargingPoint,
        boolean blanket,
        boolean waterBottle,
        boolean cctv,
        boolean gps,

        // Operator contact
        String ownerName,
        String ownerEmail
) {}
