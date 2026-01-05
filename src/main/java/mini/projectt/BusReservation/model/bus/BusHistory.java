package mini.projectt.BusReservation.model.bus;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import mini.projectt.BusReservation.model.audit.BaseAuditEntity;

@Entity
@Table(name = "bus_history")
@Data
@NoArgsConstructor
public class BusHistory  extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Bus bus;

    private String action; 
    // CREATED, UPDATED, APPROVED, REJECTED

    private String performedBy; // ADMIN EMAIL
    private LocalDateTime actionTime;
}
