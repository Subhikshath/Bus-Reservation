package mini.projectt.BusReservation.controller.ownerController;

import mini.projectt.BusReservation.dto.adminDTO.BusUpdateAdminDTO;
import mini.projectt.BusReservation.dto.ownerDTO.BusUpdateRequestDTO;
import mini.projectt.BusReservation.model.bus.BusUpdateRequest;
import mini.projectt.BusReservation.service.BusUpdateService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bus-update-requests")
public class BusUpdateApprovalController {

    private final BusUpdateService busUpdateService;

    public BusUpdateApprovalController(BusUpdateService busUpdateService) {
        this.busUpdateService = busUpdateService;
    }

    /* ========== OWNER → REQUEST UPDATE ========== */
    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    @PostMapping("/{busId}")
    public ResponseEntity<?> requestUpdate(
            @PathVariable Long busId,
            @RequestBody BusUpdateRequestDTO dto,
            Authentication auth) {

        UserDetails user = (UserDetails) auth.getPrincipal();
        busUpdateService.createUpdateRequest(busId, user.getUsername(), dto);
        return ResponseEntity.ok("Bus update request submitted");
    }

    /* ========== ADMIN → VIEW ALL (WITH DIFF) ========== */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping
    public List<BusUpdateAdminDTO> getAll() {
        return busUpdateService.getAllRequestsForAdmin();
    }

    /* ========== ADMIN → VIEW PENDING (RAW ENTITY) ========== */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/pending")
    public List<BusUpdateRequest> getPending() {
        return busUpdateService.getPendingRequests();
    }

    /* ========== ADMIN → APPROVE ========== */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id) {
        busUpdateService.approveBusUpdate(id);
        return ResponseEntity.ok("Bus update approved");
    }

    /* ========== ADMIN → DENY ========== */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/{id}/deny")
    public ResponseEntity<?> deny(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {

        busUpdateService.denyBusUpdate(
                id,
                body != null ? body.get("reason") : null
        );
        return ResponseEntity.ok("Bus update denied");
    }
}
