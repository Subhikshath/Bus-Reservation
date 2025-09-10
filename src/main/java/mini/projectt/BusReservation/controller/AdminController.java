package mini.projectt.BusReservation.controller;

import mini.projectt.BusReservation.model.Bus;
import mini.projectt.BusReservation.service.BusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private BusService busService;

    // ✅ Only ADMIN can add a bus
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")

    @PostMapping("/add-bus")
    public ResponseEntity<?> addBus(@RequestBody Bus bus) {
        if (bus.getBusNo() == null || bus.getBusNo().isBlank()
                || bus.getSource() == null || bus.getSource().isBlank()
                || bus.getDestination() == null || bus.getDestination().isBlank()
                || bus.getTravelDate() == null || bus.getTravelDate().isBlank()
                || bus.getPrice() <= 0
                || bus.getSeats() <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid bus data. Please check all fields.");
        }

        Bus savedBus = busService.addBus(bus);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBus);
    }

    // ✅ Only ADMIN can delete a bus
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")

    @DeleteMapping("/bus/{id}")
    public ResponseEntity<String> deleteBus(@PathVariable("id") Long id) {
        String message = busService.deleteBus(id);
        return ResponseEntity.ok(message);
    }

    // ✅ Only ADMIN can see all buses
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")

    @GetMapping("/buses")
    public ResponseEntity<?> getAllBuses() {
        return ResponseEntity.ok(busService.getAllBuses());
    }
}
