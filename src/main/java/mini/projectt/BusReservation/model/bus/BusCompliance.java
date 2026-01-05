package mini.projectt.BusReservation.model.bus;

import java.time.LocalDate;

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
@Table(name = "bus_compliance")
@Data
@NoArgsConstructor
public class BusCompliance {
    
      @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

     private LocalDate rcExpiry;
    private String rcNumber;
    private String insuranceNumber;
    private String permitType;
    private LocalDate insuranceExpiry;
    private LocalDate permitExpiry;
    private boolean pollutionCertificate;
}
