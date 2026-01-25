package mini.projectt.BusReservation.model.trip;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mini.projectt.BusReservation.enums.TripRequestType;
import mini.projectt.BusReservation.model.audit.BaseAuditEntity;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.enums.RequestStatus;
import mini.projectt.BusReservation.model.owner.Owner;

@Entity
@Table(name = "trip_requests")
@Getter
@Setter
@NoArgsConstructor
public class TripRequest extends BaseAuditEntity {

    /* ================= PRIMARY KEY ================= */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ================= OWNER ================= */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Owner owner;

    /* ================= BUS ================= */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    /* ================= TARGET TRIP =================
       NULL → ADD
       NOT NULL → UPDATE / PATCH / DELETE
    */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    /* ================= REQUEST TYPE ================= */
    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false, length = 20)
    private TripRequestType requestType;

    /* ================= PAYLOAD =================
       🔥 MUST BE LONGTEXT
       Stores JSON snapshot of TripDTO
    */
    @Lob
    @Column(
        name = "request_payload",
        nullable = false,
        columnDefinition = "LONGTEXT"
    )
    private String payload;

    /* ================= STATUS ================= */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestStatus status = RequestStatus.PENDING;

    /* ================= ADMIN MESSAGE ================= */
    @Column(name = "admin_message", length = 500)
    private String adminMessage;
}
