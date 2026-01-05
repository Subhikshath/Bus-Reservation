package mini.projectt.BusReservation.model.owner;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import mini.projectt.BusReservation.enums.AuditStatus;

@Entity
@Table(name = "owner_removal_audit")
@Data
@NoArgsConstructor
public class OwnerRemovalAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long ownerId;

    private Long adminUserId;

    @Column(columnDefinition = "TEXT")
    private String reason;

    private LocalDateTime removalRequestedAt;

    private LocalDateTime cleanupAt;

    @Enumerated(EnumType.STRING)
    private AuditStatus status;
}

