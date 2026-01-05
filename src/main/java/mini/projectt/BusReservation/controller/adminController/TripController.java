package mini.projectt.BusReservation.controller.adminController;

import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.service.ownerService.TripService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    @Autowired
    private TripService tripService;

    @GetMapping
    public ResponseEntity<List<Trip>> getAllTrips() {
        return ResponseEntity.ok(tripService.getAllTrips());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Trip> getTripById(@PathVariable Long id) {
        return ResponseEntity.ok(tripService.getTripById(id));
    }

    @GetMapping("/bus/{busId}")
    public ResponseEntity<List<Trip>> getTripsByBus(@PathVariable Long busId) {
        return ResponseEntity.ok(tripService.getTripsByBus(busId));
    }
}
