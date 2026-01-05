package mini.projectt.BusReservation.service.ownerService;



import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.repository.BookingRepository;

@Service
@RequiredArgsConstructor
public class OwnerEarningsService {

    private final BookingRepository bookingRepo;

    /* ================= DAILY ================= */

 public double daily(Long ownerId, LocalDate date) {
    LocalDateTime start = date.atStartOfDay();
    LocalDateTime end = date.plusDays(1).atStartOfDay();

    return bookingRepo.sumRevenueBetween(ownerId, start, end);
}



    /* ================= MONTHLY ================= */

    public double monthly(Long ownerId, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);

        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end   = ym.plusMonths(1).atDay(1).atStartOfDay();

        return bookingRepo.sumRevenueBetween(ownerId, start, end);
    }

    /* ================= YEARLY ================= */

    public double yearly(Long ownerId, int year) {
        LocalDateTime start = LocalDate.of(year, 1, 1).atStartOfDay();
        LocalDateTime end   = LocalDate.of(year + 1, 1, 1).atStartOfDay();

        return bookingRepo.sumRevenueBetween(ownerId, start, end);
    }

    public double byBus(Long ownerId, Long busId) {
    return bookingRepo.sumConfirmedRevenueByBus(busId);
}

public double byTrip(Long ownerId, Long tripId) {
        return bookingRepo.sumConfirmedRevenueByTripAndOwner(ownerId, tripId);
    }

}
