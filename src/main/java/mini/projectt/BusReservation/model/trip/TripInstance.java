package mini.projectt.BusReservation.model.trip;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "trip_instances",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"trip_id", "travel_date"})
    }
)
@Getter
@Setter
@NoArgsConstructor
public class TripInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔗 Parent Trip
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    // 📅 Date for DAILY trips
    @Column(name = "travel_date", nullable = false)
    private LocalDate travelDate;

    private int availableSeats;
    private int remainingSeats;

    @OneToMany(mappedBy = "tripInstance", cascade = CascadeType.ALL)
    private List<TripSeat> seats = new ArrayList<>();
}
