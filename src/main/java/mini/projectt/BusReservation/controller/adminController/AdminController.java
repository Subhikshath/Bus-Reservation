package mini.projectt.BusReservation.controller.adminController;

import mini.projectt.BusReservation.dto.adminDTO.TripDTO;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerDashboardDTO;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.repository.ownerRepository.OwnerRepository;
import mini.projectt.BusReservation.service.ownerService.BusService;
import mini.projectt.BusReservation.service.ownerService.TripService;
import mini.projectt.BusReservation.service.userService.UserService;

// import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication; 

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private BusService busService;
   
    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private TripService tripService;

    @Autowired
    private UserService userService;

    // =================== BUS MANAGEMENT ===================

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/add-bus")
    public ResponseEntity<?> addBus(@RequestBody Bus bus) {

        // ---------- BASIC VALIDATION ----------
        if (bus.getBusNo() == null || bus.getBusNo().isBlank()
                || bus.getBusName() == null || bus.getBusName().isBlank()
                || bus.getTotalSeats() <= 0) {

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "message", "❌ Invalid bus data. Provide busNo, busName and totalSeats."
                    )
            );
        }

        try {
            Bus savedBus = busService.addBus(bus);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "success", true,
                            "message", "✅ Bus added successfully",
                            "busId", savedBus.getId(),
                            "busNo", savedBus.getBusNo(),
                            "busName", savedBus.getBusName()
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of(
                            "success", false,
                            "message", e.getMessage()
                    )
            );
        }
    }


    // =================== GET ALL BUSES ===================
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/buses")
    public ResponseEntity<List<Bus>> getAllBuses() {
        return ResponseEntity.ok(busService.getAllBuses());
    }

    // =================== GET BUS BY ID ===================
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/bus/{id}")
    public ResponseEntity<Bus> getBusById(@PathVariable Long id) {
        Bus bus = busService.getBusById(id);
        return ResponseEntity.ok(bus);
    }

    // =================== UPDATE BUS (PUT) ===================
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/bus/{id}")
    public ResponseEntity<?> updateBus(@PathVariable Long id, @RequestBody Bus updatedBus) {
        try {
            return ResponseEntity.ok(busService.updateBus(id, updatedBus));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // =================== PATCH BUS ===================
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PatchMapping("/bus/{id}")
    public ResponseEntity<?> patchBus(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        try {
            return ResponseEntity.ok(busService.patchBus(id, updates));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // =================== DELETE BUS ===================
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/bus/{id}")
    public ResponseEntity<String> deleteBus(@PathVariable Long id) {
        return ResponseEntity.ok(busService.deleteBus(id));
    }

    // =================== TRIP MANAGEMENT ===================

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/add")
    public ResponseEntity<?> addTrip(@RequestBody TripDTO tripDTO) {
        try {
            Trip trip = tripService.addTrip(tripDTO);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "success", true,
                            "message", "✅ Trip added successfully",
                            "tripId", trip.getId(),
                            "busNo", trip.getBus().getBusNo(),
                            "source", trip.getSource(),
                            "destination", trip.getDestination(),
                            "tripType", trip.getTripType().toString()
                    )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of(
                            "success", false,
                            "error", e.getMessage()
                    )
            );
        }
    }


    // =================== UPDATE TRIP ===================
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTrip(@PathVariable Long id, @RequestBody TripDTO tripDto) {
        try {
            Trip updated = tripService.updateTrip(id, tripDto);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // =================== PATCH TRIP ===================
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PatchMapping("/{id}")
    public ResponseEntity<?> patchTrip(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        try {
            Trip updatedTrip = tripService.patchTrip(id, updates);
            return ResponseEntity.ok(updatedTrip);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    // =================== DELETE TRIP ===================
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTrip(@PathVariable Long id) {
        try {
            tripService.deleteTrip(id);
            return ResponseEntity.ok(Map.of("message", "✅ Trip deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // =================== USER MANAGEMENT ===================

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/user/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.deleteUser(id));
    }



@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@GetMapping("/admin/owners-dashboard")
public List<OwnerDashboardDTO> ownersDashboard() {
    return ownerRepository.getOwnerDashboard();
}








}
