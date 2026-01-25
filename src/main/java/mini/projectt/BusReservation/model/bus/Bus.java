package mini.projectt.BusReservation.model.bus;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import mini.projectt.BusReservation.model.owner.Owner;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.enums.BusStatus;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Entity
@Table(name = "buses")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bus_no", unique = true, nullable = false)
    private String busNo;

    @Column(name = "bus_name", nullable = false)
    private String busName;

    @Column(name = "bus_type", nullable = false)
    private String busType;

    @Column(name = "seat_type", nullable = false)
    private String seatType;

    @Column(name = "layout", nullable = false)
    private String layout;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;

    /* ================= OWNER ================= */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    @JsonIgnore   // ❗ avoid infinite JSON loop
    private Owner owner;

    /* ================= BUS SEATS ================= */
    @OneToMany(
            mappedBy = "bus",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @JsonIgnore
    private List<BusSeat> busSeats;

    /* ================= TRIPS ================= */
    @OneToMany(
            mappedBy = "bus",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @JsonIgnore
    private List<Trip> trips;

    /* ================= STATUS ================= */
    @Column(nullable = false)
    private boolean active;

    /* ================= FEATURES ================= */
    @OneToOne(mappedBy = "bus", cascade = CascadeType.ALL, orphanRemoval = true)
    private BusFeature busFeature;

    @OneToOne(mappedBy = "bus", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private BusCompliance busCompliance;



    @Enumerated(EnumType.STRING)
@Column(nullable = false)
private BusStatus status = BusStatus.ACTIVE;

@OneToMany(
    mappedBy = "bus",
    cascade = CascadeType.ALL,
    orphanRemoval = true
)
private List<BusImage> images = new ArrayList<>();


}
