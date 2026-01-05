package mini.projectt.BusReservation.controller.ownerController;

import mini.projectt.BusReservation.dto.adminDTO.DenyRequestDTO;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerRequestDTO;
import mini.projectt.BusReservation.model.owner.OwnerRequest;
import mini.projectt.BusReservation.service.ownerService.BusService;
import mini.projectt.BusReservation.service.ownerService.OwnerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/owner-requests")
public class OwnerRequestController {

    @Autowired
    private OwnerService ownerService;
     @Autowired
    private BusService busService;

    /* ================= USER → APPLY ================= */

    @PreAuthorize("hasAuthority('ROLE_USER')")
    @PostMapping
    public ResponseEntity<?> applyOwner(
            @RequestBody OwnerRequest request,
            Authentication auth) {

        ownerService.submitOwnerRequest(auth.getName(), request);
        return ResponseEntity.ok("Owner request submitted");
    }

    /* ================= ADMIN → VIEW ALL ================= */

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping
    public List<OwnerRequestDTO> getAllRequests() {
        return ownerService.getAllRequests();
    }

    /* ================= ADMIN → APPROVE ================= */

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id) {
        ownerService.approveOwnerRequest(id);
        return ResponseEntity.ok("Owner approved successfully");
    }

    /* ================= ADMIN → DENY ================= */

   @PostMapping("/{id}/deny")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public ResponseEntity<?> deny(
        @PathVariable Long id,
        @RequestBody DenyRequestDTO dto) {

    busService.denyBus(id, dto.reason());
    return ResponseEntity.ok("Bus request denied");
}


}
