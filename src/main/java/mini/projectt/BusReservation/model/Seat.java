package mini.projectt.BusReservation.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "seats")
@Data
public class Seat {

    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;

    @Column(name = "seat_number")
    private String seatNumber;

    @Column(name = "is_booked", nullable = false)
    private boolean booked = false;

    // Many seats belong to one bus
    @ManyToOne
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;
}
