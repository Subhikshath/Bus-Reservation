package mini.projectt.BusReservation.controller.adminController;

import org.springframework.security.core.Authentication;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.adminDTO.OwnerRemovalRequest;
import mini.projectt.BusReservation.service.AdminOwnerService;

@RestController
@RequestMapping("/admin/owners")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminOwnerController {

    private final AdminOwnerService adminOwnerService;

    @PatchMapping("/{ownerId}/remove")
    public void removeOwner(
            @PathVariable Long ownerId,
            @RequestBody OwnerRemovalRequest request,
            Authentication auth) {

        adminOwnerService.removeOwner(ownerId, request.getReason(), auth);
    }
}
