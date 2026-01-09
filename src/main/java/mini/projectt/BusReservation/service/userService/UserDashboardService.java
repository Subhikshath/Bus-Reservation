package mini.projectt.BusReservation.service.userService;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.userDTO.UserDashboardAnalyticsDTO;
import mini.projectt.BusReservation.dto.userDTO.UserDashboardOverviewDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class UserDashboardService {

    private final UserRepository userRepo;
    private final BookingRepository bookingRepo;

    /* ================= OVERVIEW ================= */

    public UserDashboardOverviewDTO getOverview(String email) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new UserDashboardOverviewDTO(
                bookingRepo.countTripsByUser(user.getId()),
                bookingRepo.countTicketsByUser(user.getId()),
                bookingRepo.sumAmountByUser(user.getId()),
                bookingRepo.countCancelledByUser(user.getId())
        );
    }

    /* ================= ANALYTICS ================= */

    public UserDashboardAnalyticsDTO getAnalytics(String email, String range) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate fromDate = switch (range.toUpperCase()) {
            case "WEEK" -> LocalDate.now().minusDays(7);
            case "MONTH" -> LocalDate.now().withDayOfMonth(1);
            case "YEAR" -> LocalDate.now().withDayOfYear(1);
            default -> throw new RuntimeException("Invalid range");
        };

        long trips = bookingRepo.countTripsFromDate(user.getId(), fromDate);
        long tickets = bookingRepo.countTicketsFromDate(user.getId(), fromDate);
        double totalSpent = bookingRepo.sumAmountFromDate(user.getId(), fromDate);

        return new UserDashboardAnalyticsDTO(trips, tickets, totalSpent);
    }
}