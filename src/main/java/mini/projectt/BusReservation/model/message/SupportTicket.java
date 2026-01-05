package mini.projectt.BusReservation.model.message;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "support_tickets")
@Data
public class SupportTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long senderId;
    private String senderRole;   // USER / OWNER / ADMIN

    private Long receiverId;
    private String receiverRole; // USER / OWNER / ADMIN

    private String subject;

    @Column(columnDefinition = "TEXT")
    private String content;

    // Reply / thread support
    @ManyToOne
    @JoinColumn(name = "parent_ticket_id")
    private SupportTicket parentTicket;

    private boolean isRead = false;

    private LocalDateTime createdAt = LocalDateTime.now();
}

