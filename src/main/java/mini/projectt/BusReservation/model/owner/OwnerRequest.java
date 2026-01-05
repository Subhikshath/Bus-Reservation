package mini.projectt.BusReservation.model.owner;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import mini.projectt.BusReservation.model.audit.BaseAuditEntity;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.enums.RequestStatus;

@Data
@NoArgsConstructor
@Entity
@Table(name = "owner_requests")
public class OwnerRequest extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ---------------- USER WHO REQUESTS ---------------- */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /* ---------------- COMPANY DETAILS ---------------- */
    @Column(nullable = false)
    private String companyName;

    @Column(nullable = false)
    private String companyAddress;

    @Column(nullable = false, unique = true)
    private String gstNumber;

    /* ---------------- REQUEST STATUS ---------------- */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;
}
