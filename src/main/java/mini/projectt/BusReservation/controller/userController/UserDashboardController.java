package mini.projectt.BusReservation.controller.userController;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.userDTO.UserDashboardOverviewDTO;
import mini.projectt.BusReservation.dto.userDTO.UserDashboardAnalyticsDTO;
import mini.projectt.BusReservation.security.JwtUtil;
import mini.projectt.BusReservation.service.userService.UserDashboardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/dashboard")
@RequiredArgsConstructor
public class UserDashboardController {

    private final JwtUtil jwtUtil;
    private final UserDashboardService dashboardService;

    /* ================= OVERVIEW ================= */

    @GetMapping("/overview")
    public UserDashboardOverviewDTO overview(HttpServletRequest request) {

        String token = request.getHeader("Authorization").substring(7);
        String email = jwtUtil.extractEmail(token);

        return dashboardService.getOverview(email);
    }

    /* ================= ANALYTICS ================= */

    @GetMapping("/analytics")
    public UserDashboardAnalyticsDTO analytics(
            @RequestParam String range,   // WEEK | MONTH | YEAR
            HttpServletRequest request) {

        String token = request.getHeader("Authorization").substring(7);
        String email = jwtUtil.extractEmail(token);

        return dashboardService.getAnalytics(email, range);
    }
}
