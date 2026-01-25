package mini.projectt.BusReservation.model.pricing;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mini.projectt.BusReservation.model.owner.Owner;

import java.time.LocalDate;

@Entity
@Table(name = "holiday_pricing")
@Getter
@Setter
@NoArgsConstructor
public class HolidayPricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate holidayDate;
    private String holidayName;
    private String state;
    private String source;
    private String destination;

    private double surgePercent;
    private boolean active = true;

    /* ✅ OWNER RELATION (NOT ownerId field) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Owner owner;
}
