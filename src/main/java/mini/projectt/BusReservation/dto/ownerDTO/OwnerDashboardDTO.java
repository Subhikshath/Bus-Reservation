package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OwnerDashboardDTO {

    private Long ownerId;
    private String name;
    private String phone;
    private String email;
    private String companyName;
    private String companyAddress;
    private String gstNumber;
    private boolean active;
    private long totalBuses;
    
}
