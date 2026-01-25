package mini.projectt.BusReservation.model.bus;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import mini.projectt.BusReservation.model.audit.BaseAuditEntity;
import mini.projectt.BusReservation.model.enums.RequestStatus;
import mini.projectt.BusReservation.model.owner.Owner;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@Entity
@Table(name = "bus_requests")
public class BusRequest  extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ================= BUS DETAILS ================= */

    @Column(nullable = false)
    private String busNo;

    @Column(nullable = false)
    private String busName;

    @Column(nullable = false)
    private String busType;   // AC / NON-AC

    @Column(nullable = false)
    private String seatType;  // SEATER / SLEEPER

    @Column(nullable = false)
    private String layout;    // 2+2, 2+1

    @Column(nullable = false)
    private int totalSeats;


    @ElementCollection
@CollectionTable(name = "bus_request_gender_seats")
@Column(name = "seat_number")
private List<String> genderRestrictedSeats;


@OneToMany(mappedBy = "busRequest", cascade = CascadeType.ALL)
private List<BusRequestImage> images;

@OneToMany(mappedBy = "busRequest", cascade = CascadeType.ALL)
private List<BusRequestDocument> documents;

    /* ================= FEATURES (TEMP STORAGE) ================= */

    // Features
private boolean wifi;
private boolean chargingPoint;
private boolean blanket;
private boolean waterBottle;
private boolean cctv;
private boolean gps;
private boolean emergencyExit;

// Compliance
private String rcNumber;
private String insuranceNumber;
private String permitType;
private LocalDate insuranceExpiry;
private LocalDate permitExpiry;
private boolean pollutionCertificate;


    /* ================= OWNER ================= */

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private Owner owner;

    /* ================= APPROVAL ================= */

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;   // PENDING / APPROVED / REJECTED

    @Column(length = 500)
    private String adminMessage;

    private LocalDateTime requestedAt;
}
