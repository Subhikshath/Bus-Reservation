package mini.projectt.BusReservation.model.bus;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "bus_seats")
public class BusSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ---------------- RELATION ---------------- */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    /* ---------------- SEAT INFO ---------------- */
    @Column(name = "seat_number", nullable = false)
    private String seatNumber;

    @Column(name = "seat_position", nullable = false)
    private String seatPosition; // WINDOW, MIDDLE, AISLE

    @Column(name = "seat_type", nullable = false)
    private String seatType; // SEATER, SLEEPER, SEMI_SLEEPER

    @Column(name = "seat_level")
    private String seatLevel; // LOWER, UPPER (for sleeper)

    @Column(name = "seat_batch")
    private String seatBatch; // BATCH-1, BATCH-2

    @Column(name = "seat_row", nullable = false)
    private String seatRow;
}
