package mini.projectt.BusReservation.controller.userController;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.userDTO.DeletedTripDTO;
import mini.projectt.BusReservation.dto.userDTO.UserTripDTO;
import mini.projectt.BusReservation.dto.userDTO.UserTripDetailsDTO;
import mini.projectt.BusReservation.security.JwtUtil;
import mini.projectt.BusReservation.service.userService.UserTripHistoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/trips")
@RequiredArgsConstructor
public class UserTripHistoryController {

    private final JwtUtil jwtUtil;
    private final UserTripHistoryService historyService;

    /* ================= VISIBLE TRIPS ================= */

    @GetMapping
    public List<UserTripDTO> myTrips(HttpServletRequest request) {

        String email = jwtUtil.extractEmail(
                request.getHeader("Authorization").substring(7)
        );

        return historyService.getVisibleTrips(email);
    }

    /* ================= SOFT DELETE ================= */

    @DeleteMapping("/{bookingCode}")
    public void deleteFromHistory(
            @PathVariable String bookingCode,
            HttpServletRequest request) {

        String email = jwtUtil.extractEmail(
                request.getHeader("Authorization").substring(7)
        );

        historyService.softDeleteTrip(email, bookingCode);
    }

    /* ================= RECYCLE BIN ================= */

    @GetMapping("/recycle-bin")
    public List<DeletedTripDTO> recycleBin(HttpServletRequest request) {

        String email = jwtUtil.extractEmail(
                request.getHeader("Authorization").substring(7)
        );

        return historyService.getDeletedTrips(email);
    }

    /* ================= RESTORE ================= */

    @PostMapping("/restore/{bookingCode}")
    public void restoreTrip(
            @PathVariable String bookingCode,
            HttpServletRequest request) {

        String email = jwtUtil.extractEmail(
                request.getHeader("Authorization").substring(7)
        );

        historyService.restoreTrip(email, bookingCode);
    }

    @GetMapping("/{bookingCode}")
public UserTripDetailsDTO tripDetails(
        @PathVariable String bookingCode,
        HttpServletRequest request) {

    String email = jwtUtil.extractEmail(
            request.getHeader("Authorization").substring(7)
    );

    return historyService.getTripDetails(email, bookingCode);
}

}
