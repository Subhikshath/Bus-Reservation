package mini.projectt.BusReservation.dto.search;

import java.time.LocalDate;
import java.time.LocalTime;

public record BusSearchRequestDTO(

        // REQUIRED
        String source,
        String destination,
        LocalDate travelDate,

        // PRICE RANGE
        Double minPrice,
        Double maxPrice,

        // TIME RANGE
        LocalTime fromTime,
        LocalTime toTime,

        // BUS TYPE
        String busType,     // AC / NON-AC
        String seatType,    // SEATER / SLEEPER

        // FEATURES
        Boolean wifi,
        Boolean chargingPoint,
        Boolean blanket,
        Boolean waterBottle,
        Boolean cctv,
        Boolean gps
) {}
