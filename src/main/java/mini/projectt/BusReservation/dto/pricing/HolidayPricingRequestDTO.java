package mini.projectt.BusReservation.dto.pricing;

import lombok.Data;

import java.time.LocalDate;

@Data
public class HolidayPricingRequestDTO {

    private LocalDate holidayDate;
    private String holidayName;

    private String state;
    private String source;
    private String destination;

    private double surgePercent;
}
