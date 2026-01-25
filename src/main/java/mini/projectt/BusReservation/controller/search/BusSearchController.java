package mini.projectt.BusReservation.controller.search;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import mini.projectt.BusReservation.dto.search.BusSearchRequestDTO;
import mini.projectt.BusReservation.dto.search.TripResponseDTO;
import mini.projectt.BusReservation.dto.search.TripSearchResponseDTO;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.service.search.TripSearchService;

@RestController
@RequestMapping("/api/buses")
public class BusSearchController {

    private final TripSearchService tripSearchService;

    public BusSearchController(TripSearchService tripSearchService) {
        this.tripSearchService = tripSearchService;
    }

   @PostMapping("/search")
public ResponseEntity<List<TripSearchResponseDTO>> searchBuses(
        @RequestBody BusSearchRequestDTO dto) {

    List<Trip> trips = tripSearchService.searchTrips(dto);

    return ResponseEntity.ok(
        trips.stream()
             .map(this::mapToSearchDTO)
             .toList()
    );
}

private TripSearchResponseDTO mapToSearchDTO(Trip trip) {

    String frontImageUrl = trip.getBus()
            .getImages()
            .stream()
            .filter(img -> "FRONT".equals(img.getAngle()))
            .map(img -> img.getImageUrl())
            .findFirst()
            .orElse(null); // fallback handled in frontend

    return new TripSearchResponseDTO(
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
