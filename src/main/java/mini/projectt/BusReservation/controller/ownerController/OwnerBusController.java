package mini.projectt.BusReservation.controller.ownerController;

// import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import mini.projectt.BusReservation.service.ownerService.BusService;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/owner")
public class OwnerBusController {

    @Autowired
    private BusService busService;

    /* =========================================
       OWNER → VIEW ONLY HIS BUSES
       ========================================= */
    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    @GetMapping("/my-buses")
    public ResponseEntity<?> getMyBuses(Authentication auth) {

        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        String email = userDetails.getUsername();

        return ResponseEntity.ok(busService.getOwnerBuses(email));
    }

 @PreAuthorize("hasAuthority('ROLE_OWNER')")
    @GetMapping("/my-buses/{busId}")
    public ResponseEntity<?> getBusDetails(
            @PathVariable Long busId,
            Authentication auth) {

        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        String email = userDetails.getUsername();

        return ResponseEntity.ok(
                busService.getBusFullDetails(busId, email)
        );
    }


}
