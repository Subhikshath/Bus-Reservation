package mini.projectt.BusReservation.model.bus;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "bus_request_images")
@Data
@NoArgsConstructor
public class BusRequestImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bus_request_id", nullable = false)
    private BusRequest busRequest;

    @Column(nullable = false)
    private String imageUrl;

    @Column(nullable = false)
    private String angle; // FRONT, BACK, LEFT, RIGHT
}
