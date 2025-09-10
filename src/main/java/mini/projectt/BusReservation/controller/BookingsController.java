package mini.projectt.BusReservation.controller;

import mini.projectt.BusReservation.dto.BookingDTO;
import mini.projectt.BusReservation.model.Bookings;
import mini.projectt.BusReservation.model.Bus;
import mini.projectt.BusReservation.model.User;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.BusRepository;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.jwt.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingsController {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final BusRepository busRepository;
    private final JwtUtil jwtUtil;

    public BookingsController(BookingRepository bookingRepository,
                              UserRepository userRepository,
                              BusRepository busRepository,
                              JwtUtil jwtUtil) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.busRepository = busRepository;
        this.jwtUtil = jwtUtil;
    }

    // ✅ Book a ticket using logged-in user
    @PostMapping("/book")
    public ResponseEntity<String> bookTicket(@RequestBody BookingDTO request,
                                             HttpServletRequest httpRequest) {

        // 1. Extract token
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);

        // 2. Get user from token
        String email = jwtUtil.extractEmail(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 3. Get bus
        Bus bus = busRepository.findById(request.getBusId())
                .orElseThrow(() -> new RuntimeException("Bus not found"));

        // 4. Book each seat
        StringBuilder responseMessage = new StringBuilder();
        for (String seatNumber : request.getSeatNumbers()) {

            boolean seatTaken = bookingRepository.existsByBusAndSeatNumberAndStatus(
                    bus, String.valueOf(seatNumber), "BOOKED");

            if (seatTaken) {
                responseMessage.append("❌ Seat ").append(seatNumber).append(" is already booked. \n");
                continue;
            }

            Bookings booking = new Bookings();
            booking.setUser(user);
            booking.setBus(bus);
            booking.setSeatNumber(String.valueOf(seatNumber));
            booking.setStatus("BOOKED");

            bookingRepository.save(booking);
            responseMessage.append("✅ Seat ").append(seatNumber).append(" booked successfully. \n");
        }

        return ResponseEntity.ok(responseMessage.toString());
    }


    // ✅ Cancel booking (user can cancel their own booking)
    @PutMapping("/cancel/{id}")
    public ResponseEntity<String> cancelBooking(@PathVariable Long id) {
        Bookings booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if ("CANCELLED".equals(booking.getStatus())) {
            return ResponseEntity.badRequest().body("Booking already cancelled!");
        }

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        return ResponseEntity.ok("Booking cancelled successfully!");
    }






    // ✅ Get bookings for logged-in user
    @GetMapping("/my")
    public List<Bookings> getMyBookings(HttpServletRequest httpRequest) {
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return bookingRepository.findByUser(user);
    }

    // Optional: Get all bookings (admin)
    @GetMapping
    public List<Bookings> getAllBookings() {
        return bookingRepository.findAll();
    }
}
