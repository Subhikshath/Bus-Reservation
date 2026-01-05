package mini.projectt.BusReservation.model.bus;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bus_features")
@Data
@NoArgsConstructor
public class BusFeature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    private boolean wifi;
    private boolean chargingPoint;
    private boolean blanket;
    private boolean waterBottle;
    private boolean cctv;
    private boolean gps;
    private boolean emergencyExit;
}
