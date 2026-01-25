package mini.projectt.BusReservation.controller.trip;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import mini.projectt.BusReservation.dto.trip.TripDetailsResponseDTO;
import mini.projectt.BusReservation.service.trip.TripDetailsService;

@RestController
@RequestMapping("/api/trips")
public class TripDetailsController {

    private final TripDetailsService tripDetailsService;

    public TripDetailsController(TripDetailsService tripDetailsService) {
        this.tripDetailsService = tripDetailsService;
    }

    @GetMapping("/{tripId}/details")
    public ResponseEntity<TripDetailsResponseDTO> getTripDetails(
            @PathVariable Long tripId) {

        return ResponseEntity.ok(
                tripDetailsService.getTripDetails(tripId)
        );
    }
}
