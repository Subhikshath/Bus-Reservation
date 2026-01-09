package mini.projectt.BusReservation.service.userService;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.userDTO.UserSpendingDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class UserSpendingService {

    private final UserRepository userRepo;
    private final BookingRepository bookingRepo;

    public UserSpendingDTO getSpending(String email, String range) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate fromDate = switch (range.toUpperCase()) {
            case "WEEK" -> LocalDate.now().minusDays(7);
            case "MONTH" -> LocalDate.now().withDayOfMonth(1);
            case "YEAR" -> LocalDate.now().withDayOfYear(1);
            default -> throw new RuntimeException("Invalid range");
        };

        double totalSpent = bookingRepo.sumAmountFromDate(user.getId(), fromDate);
        long tickets = bookingRepo.countTicketsFromDate(user.getId(), fromDate);
        double avgPrice = tickets == 0 ? 0 : totalSpent / tickets;

        return new UserSpendingDTO(totalSpent, avgPrice, tickets);
    }
}
