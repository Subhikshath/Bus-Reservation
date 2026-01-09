package mini.projectt.BusReservation.controller.userController;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import mini.projectt.BusReservation.dto.adminDTO.ContactAdminDTO;
import mini.projectt.BusReservation.dto.ownerDTO.ContactOwnerDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.service.SupportTicketService;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    @Autowired
    private SupportTicketService supportTicketService;

    @Autowired
    private UserRepository userRepository;

    @PreAuthorize("hasAuthority('ROLE_USER')")
    @PostMapping("/admin")
    public ResponseEntity<?> contactAdmin(
            @RequestBody ContactAdminDTO dto,
            Authentication auth) {

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        supportTicketService.createTicketToAdmin(
                user, dto.getSubject(), dto.getMessage());

        return ResponseEntity.ok("Message sent to admin");
    }

    @PreAuthorize("hasAuthority('ROLE_USER')")
    @PostMapping("/owner")
    public ResponseEntity<?> contactOwner(
            @RequestBody ContactOwnerDTO dto,
            Authentication auth) {

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        supportTicketService.createTicketToOwner(
                user,
                dto.getBusId(),
                dto.getSubject(),
                dto.getMessage());

        return ResponseEntity.ok("Message sent to bus owner");
    }

@PreAuthorize("hasAuthority('ROLE_OWNER')")
@PostMapping("/owner-to-admin")
public ResponseEntity<?> ownerContactAdmin(
        @RequestBody ContactAdminDTO dto,
        Authentication auth) {

    User ownerUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Owner not found"));

    supportTicketService.createOwnerAdminTicket(
            ownerUser,
            dto.getSubject(),
            dto.getMessage()
    );

    return ResponseEntity.ok("Message sent to admin");
}



}
