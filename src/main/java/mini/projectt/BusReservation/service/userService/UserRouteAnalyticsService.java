package mini.projectt.BusReservation.service.userService;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.userDTO.UserRouteAnalyticsDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserRouteAnalyticsService {

    private final UserRepository userRepo;
    private final BookingRepository bookingRepo;

    public List<UserRouteAnalyticsDTO> getRouteAnalytics(String email) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return bookingRepo.routeAnalyticsByUser(user.getId());
    }
}
