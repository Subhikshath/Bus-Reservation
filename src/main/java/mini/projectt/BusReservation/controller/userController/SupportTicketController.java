package mini.projectt.BusReservation.controller.userController;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import mini.projectt.BusReservation.dto.ReplySupportTicketDTO;
import mini.projectt.BusReservation.dto.SendSupportTicketDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.message.SupportTicket;
import mini.projectt.BusReservation.repository.SupportTicketRepository;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.service.SupportTicketService;

@RestController
@RequestMapping("/api/support-tickets")
public class SupportTicketController {

    @Autowired
    private SupportTicketService ticketService;

    @Autowired
    private SupportTicketRepository ticketRepo;

    @Autowired
    private UserRepository userRepository;

    @PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_OWNER','ROLE_ADMIN')")
    @PostMapping("/send")
    public String send(
            @RequestBody SendSupportTicketDTO dto,
            Authentication auth) {

        User sender = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        ticketService.sendTicket(sender, dto);
        return "Support ticket sent";
    }

    @PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_OWNER','ROLE_ADMIN')")
    @PostMapping("/reply")
    public String reply(
            @RequestBody ReplySupportTicketDTO dto,
            Authentication auth) {

        User sender = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        ticketService.reply(sender, dto);
        return "Reply sent";
    }

    @PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_OWNER','ROLE_ADMIN')")
    @GetMapping("/inbox")
    public List<SupportTicket> inbox(Authentication auth) {

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ticketRepo.findInbox(user.getId(), user.getRole());
    }



    @PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_OWNER','ROLE_ADMIN')")
@GetMapping("/conversation/{ticketId}")
public List<SupportTicket> conversation(
        @PathVariable Long ticketId,
        Authentication auth) {

    User user = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));

    SupportTicket root = ticketRepo.findById(ticketId)
            .orElseThrow(() -> new RuntimeException("Ticket not found"));

    // 🔒 SECURITY CHECK
    if (!root.getSenderId().equals(user.getId()) &&
        !root.getReceiverId().equals(user.getId())) {
        throw new RuntimeException("Access denied");
    }

    return ticketRepo.findConversation(ticketId);
}


@PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_OWNER','ROLE_ADMIN')")
@PutMapping("/{ticketId}/read")
public ResponseEntity<?> markAsRead(
        @PathVariable Long ticketId,
        Authentication auth) {

    User user = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));

    ticketService.markAsRead(ticketId, user);
    return ResponseEntity.ok("Marked as read");
}



}
