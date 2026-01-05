package mini.projectt.BusReservation.model.message;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import mini.projectt.BusReservation.model.auth.User;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ---------------- SENDER ---------------- */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    /* ---------------- RECEIVER ---------------- */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    /* ---------------- MESSAGE CONTENT ---------------- */
    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, length = 2000)
    private String content;

    /* ---------------- METADATA ---------------- */
    @Column(nullable = false)
    private LocalDateTime sentAt;

    @Column(nullable = false)
    private boolean readStatus = false;
}
