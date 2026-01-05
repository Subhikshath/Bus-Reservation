package mini.projectt.BusReservation.model.owner;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.bus.Bus;
import java.time.LocalDateTime;
import mini.projectt.BusReservation.enums.OwnerStatus;


@Entity
@Table(name = "owners")
@Data
@NoArgsConstructor
public class Owner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ================= USER ================= */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /* ================= COMPANY ================= */
    @Column(nullable = false)
    private String companyName;

    @Column(nullable = false)
    private String companyAddress;

    @Column(nullable = false)
    private String gstNumber;

    @Column(nullable = false)
    private boolean active;

    /* ================= BUSES ================= */
    @OneToMany(mappedBy = "owner", fetch = FetchType.LAZY)
    @JsonIgnore   // ❗ avoid infinite JSON loop
    private List<Bus> buses;


    /* ================= STATUS MANAGEMENT ================= */

@Enumerated(EnumType.STRING)
@Column(nullable = false)
private OwnerStatus status = OwnerStatus.ACTIVE;

@Column(columnDefinition = "TEXT")
private String removalReason;

private LocalDateTime removalRequestedAt;

private LocalDateTime removedAt;

}
