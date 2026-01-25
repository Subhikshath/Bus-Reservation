package mini.projectt.BusReservation.dto.search;

import java.time.LocalTime;

import mini.projectt.BusReservation.model.bus.BusImage;
import mini.projectt.BusReservation.model.trip.Trip;

public record TripResponseDTO(
        Long tripId,
        String busName,
        String busType,
        String seatType,
        String source,
        String destination,
        LocalTime departureTime,
        double price,
        String frontImageUrl   // 👈 ADD THIS
) {

    public static TripResponseDTO from(Trip trip) {

        String frontImageUrl = trip.getBus()
                .getImages()
                .stream()
                .filter(img -> "FRONT".equalsIgnoreCase(img.getAngle()))
                .map(BusImage::getImageUrl)
                .findFirst()
                .orElse(null);

        return new TripResponseDTO(
                trip.getId(),
                trip.getBus().getBusName(),
                trip.getBus().getBusType(),
                trip.getBus().getSeatType(),
                trip.getSource(),
                trip.getDestination(),
                trip.getDepartureTime(),
                trip.getPrice(),
                frontImageUrl
        );
    }
}
