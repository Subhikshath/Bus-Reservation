package mini.projectt.BusReservation.service.userService;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.userDTO.UserAnalyticsDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserAnalyticsService {

    private final UserRepository userRepo;
    private final BookingRepository bookingRepo;

    public UserAnalyticsDTO getUserAnalytics(String email) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new UserAnalyticsDTO(
                bookingRepo.countTripsByUser(user.getId()),
                bookingRepo.countTicketsByUser(user.getId()),
                bookingRepo.countCancelledByUser(user.getId())
        );
    }
}
