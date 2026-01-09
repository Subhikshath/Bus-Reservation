package mini.projectt.BusReservation.controller.userController;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.BookingDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.TripRepository;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.security.JwtUtil;
import mini.projectt.BusReservation.service.BookingsService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingsController {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final BookingsService bookingsService;
    private final BookingRepository bookingRepository;

  
    /* ================= GET MY BOOKINGS ================= */

    @GetMapping("/my")
    public ResponseEntity<List<Bookings>> getMyBookings(
            HttpServletRequest httpRequest
    ) {

        String token = httpRequest.getHeader("Authorization").substring(7);
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(
                bookingRepository.findByUser(user)
        );
    }

    /* ================= GET BOOKINGS BY BOOKING CODE ================= */

    @GetMapping("/by-code/{bookingCode}")
    public ResponseEntity<List<Bookings>> getBookingsByBookingCode(
            @PathVariable String bookingCode
    ) {

        List<Bookings> bookings =
                bookingRepository.findAllByBookingCode(bookingCode);

        if (bookings.isEmpty()) {
            throw new RuntimeException("Invalid booking code");
        }

        return ResponseEntity.ok(bookings);
    }

    /* ================= ADMIN / DEBUG ================= */

    @GetMapping
    public ResponseEntity<List<Bookings>> getAllBookings() {
        return ResponseEntity.ok(bookingsService.getAllBookings());
    }
}
