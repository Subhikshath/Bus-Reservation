package mini.projectt.BusReservation.model.bus;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
// import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import mini.projectt.BusReservation.model.audit.BaseAuditEntity;
import mini.projectt.BusReservation.model.enums.RequestStatus;
import mini.projectt.BusReservation.model.owner.Owner;

@Entity
@Table(name = "bus_update_requests")
@Data
@NoArgsConstructor
public class BusUpdateRequest extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ========= TARGET BUS ========= */
    @ManyToOne
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    /* ========= WHO REQUESTED ========= */
    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private Owner owner;

    /* ========= UPDATE DATA ========= */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String updatePayload; // JSON string

    /* ========= APPROVAL ========= */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    @Column(length = 500)
    private String adminMessage;

 // ✅ ADD THIS
    private LocalDateTime actionedAt;
}

