package mini.projectt.BusReservation.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import mini.projectt.BusReservation.dto.ReplySupportTicketDTO;
import mini.projectt.BusReservation.dto.SendSupportTicketDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.message.SupportTicket;
import mini.projectt.BusReservation.model.owner.Owner;
import mini.projectt.BusReservation.repository.BusRepository;
import mini.projectt.BusReservation.repository.SupportTicketRepository;
import mini.projectt.BusReservation.repository.UserRepository;

@Service
public class SupportTicketService {

    @Autowired
    private SupportTicketRepository ticketRepo;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BusRepository busRepository;

    @Autowired
    private EmailService emailService;

    /* =========================
       GENERAL SEND
       ========================= */
    public void sendTicket(User sender, SendSupportTicketDTO dto) {

        SupportTicket ticket = new SupportTicket();
        ticket.setSenderId(sender.getId());
        ticket.setSenderRole(sender.getRole());
        ticket.setReceiverId(dto.getReceiverId());
        ticket.setReceiverRole(dto.getReceiverRole());
        ticket.setSubject(dto.getSubject());
        ticket.setContent(dto.getContent());

        ticketRepo.save(ticket);
    }

    /* =========================
       REPLY
       ========================= */
    public void reply(User sender, ReplySupportTicketDTO dto) {

    SupportTicket parent = ticketRepo.findById(dto.getParentTicketId())
            .orElseThrow(() -> new RuntimeException("Ticket not found"));

    SupportTicket reply = new SupportTicket();
    reply.setSenderId(sender.getId());
    reply.setSenderRole(sender.getRole());

    reply.setReceiverId(parent.getSenderId());
    reply.setReceiverRole(parent.getSenderRole());

    reply.setContent(dto.getContent());
    reply.setParentTicket(parent);

    ticketRepo.save(reply);

    // 🔔 EMAIL NOTIFICATION (NEW PART ONLY)
    User receiver = userRepository.findById(parent.getSenderId())
            .orElseThrow(() -> new RuntimeException("Receiver not found"));

    emailService.sendEmail(
            receiver.getEmail(),
            "Re: " + parent.getSubject(),
            dto.getContent()
    );
}

    /* =========================
       USER → ADMIN
       ========================= */
    public void createTicketToAdmin(User sender, String subject, String message) {

    User admin = userRepository.findFirstByRole("ROLE_ADMIN")
            .orElseThrow(() -> new RuntimeException("Admin not found"));

    SupportTicket ticket = new SupportTicket();
    ticket.setSenderId(sender.getId());
    ticket.setSenderRole(sender.getRole());
    ticket.setReceiverId(admin.getId());
    ticket.setReceiverRole(admin.getRole());
    ticket.setSubject(subject);
    ticket.setContent(message);

    ticketRepo.save(ticket);

    // ✅ Send email
    emailService.sendEmail(
            admin.getEmail(),
            subject,
            message
    );
}



@Transactional
public void markAsRead(Long ticketId, User user) {

    SupportTicket ticket = ticketRepo.findById(ticketId)
            .orElseThrow(() -> new RuntimeException("Ticket not found"));

    // 🔒 Only receiver can mark as read
    if (!ticket.getReceiverId().equals(user.getId())) {
        throw new RuntimeException("Not allowed");
    }

    ticketRepo.markAsRead(ticketId);
}



    /* =========================
       USER → OWNER (BUS)
       ========================= */
   public void createTicketToOwner(
        User sender,
        Long busId,
        String subject,
        String message) {

    Bus bus = busRepository.findById(busId)
            .orElseThrow(() -> new RuntimeException("Bus not found"));

    // ✅ Step 1: get Owner
    Owner owner = bus.getOwner();

    // ✅ Step 2: get User from Owner
    User ownerUser = owner.getUser();

    SupportTicket ticket = new SupportTicket();
    ticket.setSenderId(sender.getId());
    ticket.setSenderRole(sender.getRole());
    ticket.setReceiverId(ownerUser.getId());
    ticket.setReceiverRole("OWNER");
    ticket.setSubject(subject);
    ticket.setContent(message);

    ticketRepo.save(ticket);

    // ✅ Send email to owner's USER email
    emailService.sendEmail(
            ownerUser.getEmail(),
            subject,
            message
    );
}


public void createOwnerAdminTicket(
        User owner,
        String subject,
        String message) {

    // find admin
    User admin = userRepository.findFirstByRole("ROLE_ADMIN")
            .orElseThrow(() -> new RuntimeException("Admin not found"));

    // create ROOT ticket
    SupportTicket ticket = new SupportTicket();
    ticket.setSenderId(owner.getId());
    ticket.setSenderRole("ROLE_OWNER");
    ticket.setReceiverId(admin.getId());
    ticket.setReceiverRole("ROLE_ADMIN");
    ticket.setSubject(subject);
    ticket.setContent(message);
    ticket.setParentTicket(null); // ROOT

    ticketRepo.save(ticket);

    // 📧 email notification
    emailService.sendEmail(
            admin.getEmail(),
            "[Owner Message] " + subject,
            message
    );
}



}
