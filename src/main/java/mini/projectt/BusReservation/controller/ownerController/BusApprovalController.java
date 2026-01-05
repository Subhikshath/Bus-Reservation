package mini.projectt.BusReservation.controller.ownerController;

import mini.projectt.BusReservation.dto.adminDTO.DenyRequestDTO;
import mini.projectt.BusReservation.dto.ownerDTO.BusRequestDTO;
import mini.projectt.BusReservation.dto.ownerDTO.BusRequestResponseDTO;
import mini.projectt.BusReservation.service.ownerService.BusService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bus-requests")
public class BusApprovalController {

    @Autowired
    private BusService busService;

    /* =====================================================
       OWNER → REQUEST NEW BUS
       (ROLE_OWNER enforced in SecurityFilterChain)
       ===================================================== */

    @PostMapping
    public ResponseEntity<?> requestBus(
            @RequestBody BusRequestDTO dto,
            Authentication auth) {

        // Get logged-in owner email safely
        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        String email = userDetails.getUsername();

        busService.submitBusRequest(email, dto);
        return ResponseEntity.ok("Bus request submitted");
    }

    /* =====================================================
       ADMIN → VIEW ALL BUS REQUESTS
       (ROLE_ADMIN enforced in SecurityFilterChain)
       ===================================================== */

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping
    public ResponseEntity<List<BusRequestResponseDTO>> getAllRequests() {
        return ResponseEntity.ok(busService.getAllBusRequests());
    }
    /* =====================================================
       ADMIN → APPROVE BUS REQUEST
       (ROLE_ADMIN enforced in SecurityFilterChain)
       ===================================================== */

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approveBus(@PathVariable Long id) {

        busService.approveBus(id);
        return ResponseEntity.ok("✅ Bus approved and added successfully");
    }

    /* =====================================================
       ADMIN → DENY BUS REQUEST
       (ROLE_ADMIN enforced in SecurityFilterChain)
       ===================================================== */

   @PreAuthorize("hasAuthority('ROLE_ADMIN')")
@PostMapping("/{id}/deny")
public ResponseEntity<?> denyBus(
        @PathVariable Long id,
        @RequestBody DenyRequestDTO dto) {

    busService.denyBus(id, dto.reason());
    return ResponseEntity.ok("Bus request denied");
}

}
