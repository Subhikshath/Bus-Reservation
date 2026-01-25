package mini.projectt.BusReservation.controller.ownerController;

import mini.projectt.BusReservation.dto.adminDTO.TripDTO;
import mini.projectt.BusReservation.dto.adminDTO.TripRequestAdminDTO;
import mini.projectt.BusReservation.enums.TripRequestType;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.service.ownerService.TripRequestService;
import mini.projectt.BusReservation.service.ownerService.TripService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trip-requests")
public class TripRequestController {

    private final TripRequestService tripRequestService;
    private final TripService tripService;
    private final ObjectMapper mapper;

    public TripRequestController(
            TripRequestService tripRequestService,
            TripService tripService,
            ObjectMapper mapper) {

        this.tripRequestService = tripRequestService;
        this.tripService = tripService;
        this.mapper = mapper;
    }

    /* ============================================================
     * OWNER → CREATE REQUESTS
     * ============================================================ */

    // ---------- ADD ----------
      // ✅ ADD TRIP REQUEST (OWNER)
    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    @PostMapping("/add/{busId}")
    public ResponseEntity<String> requestAddTrip(
            @PathVariable Long busId,
            @Valid @RequestBody TripDTO dto,
            Authentication auth) {

        tripRequestService.createAddRequest(
                auth.getName(),
                busId,
                dto
        );

        return ResponseEntity.ok("Trip ADD request submitted for approval");
    }

    // ---------- UPDATE ----------
    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    @PostMapping("/update/{tripId}")
    public ResponseEntity<?> requestUpdateTrip(
            @PathVariable Long tripId,
            @RequestBody TripDTO dto,
            Authentication auth) {

        tripRequestService.createTripRequest(
                auth.getName(),
                tripId,
                TripRequestType.UPDATE,
                dto
        );

        return ResponseEntity.ok("Trip UPDATE request submitted");
    }

    // ---------- PATCH ----------
    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    @PostMapping("/patch/{tripId}")
    public ResponseEntity<?> requestPatchTrip(
            @PathVariable Long tripId,
            @RequestBody Map<String, Object> patch,
            Authentication auth) {

        tripRequestService.createTripRequest(
                auth.getName(),
                tripId,
                TripRequestType.PATCH,
                patch
        );

        return ResponseEntity.ok("Trip PATCH request submitted");
    }

    // ---------- DELETE ----------
    @PreAuthorize("hasAuthority('ROLE_OWNER')")
@PostMapping("/delete/{tripId}")
public ResponseEntity<?> requestDeleteTrip(
        @PathVariable Long tripId,
        Authentication auth) {

    tripRequestService.createTripRequest(
            auth.getName(),
            tripId,
            TripRequestType.DELETE,
            Map.of()
    );

    return ResponseEntity.ok(
            "Trip DELETE request submitted for admin approval"
    );
}


    /* ============================================================
     * ADMIN → READ OPERATIONS
     * ============================================================ */

 @PreAuthorize("hasAuthority('ROLE_ADMIN')")
@GetMapping
public ResponseEntity<List<TripRequestAdminDTO>> getTripRequestsForAdmin() {
    return ResponseEntity.ok(
            tripRequestService.getAllTripRequestsForAdmin()
    );
}



    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/pending")
    public List<TripRequestAdminDTO> getPendingForAdmin() {
        return tripRequestService.getPendingForAdmin();
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/bus/{busId}")
    public List<TripRequestAdminDTO> getByBusForAdmin(
            @PathVariable Long busId) {

        return tripRequestService.getByBusForAdmin(busId);
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/owner/{ownerId}")
    public List<TripRequestAdminDTO> getByOwnerForAdmin(
            @PathVariable Long ownerId) {

        return tripRequestService.getByOwnerForAdmin(ownerId);
    }

    /* ============================================================
     * ADMIN → APPROVE / DENY
     * ============================================================ */

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/{requestId}/approve")
    public ResponseEntity<?> approveRequest(
            @PathVariable Long requestId) {

        tripRequestService.approve(requestId);
        return ResponseEntity.ok("Trip request approved");
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/{requestId}/deny")
    public ResponseEntity<?> denyRequest(
            @PathVariable Long requestId,
            @RequestBody(required = false) String body) {

        String reason = "Denied by admin";

        if (body != null && !body.isBlank()) {
            try {
                Map<String, String> map =
                        mapper.readValue(body, Map.class);
                reason = map.getOrDefault("reason", reason);
            } catch (Exception ignored) {}
        }

        tripRequestService.deny(requestId, reason);
        return ResponseEntity.ok("Trip request denied");
    }
}
