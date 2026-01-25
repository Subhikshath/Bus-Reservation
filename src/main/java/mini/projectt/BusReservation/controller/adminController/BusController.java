package mini.projectt.BusReservation.controller.adminController;

import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.service.ownerService.BusService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/buses")
public class BusController {
    
    @Autowired
    private BusService busService;

    @GetMapping
    public List<Bus> getAllBuses() {
        return busService.getAllBuses();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bus> getBusById(@PathVariable Long id) {
        try {
            Bus bus = busService.getBusById(id);
            return ResponseEntity.ok(bus);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/identifier")
    public ResponseEntity<?> getBusByIdentifier(@RequestParam(required = false) String busNo,
                                                @RequestParam(required = false) String busName) {
        try {
            return ResponseEntity.ok(busService.getBusByIdentifier(busNo, busName));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Bus>> searchBuses(@RequestParam String source,
                                                 @RequestParam String destination,
                                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate travelDate) {
        return ResponseEntity.ok(busService.searchBuses(source, destination, travelDate));
    }
}
