package mini.projectt.BusReservation.service;

import jakarta.transaction.Transactional;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.enums.BusStatus;
import mini.projectt.BusReservation.enums.OwnerStatus;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class BookingsService {

    @Autowired
    private BookingRepository bookingRepository;

    /**
     * ✅ CREATE BOOKING (WITH OWNER & BUS STATUS CHECK)
     */
    // @Transactional
    // public Bookings createBooking(Bookings booking) {

    //     if (booking == null || booking.getTrip() == null) {
    //         throw new IllegalArgumentException("Booking or Trip cannot be null");
    //     }

    //     Trip trip = booking.getTrip();
    //     Bus bus = trip.getBus();

    //     /* ================= CRITICAL BUSINESS RULE ================= */

    //     // ❌ Block booking if OWNER is RESTRICTED or REMOVED
    //     if (bus.getOwner().getStatus() != OwnerStatus.ACTIVE) {
    //         throw new RuntimeException(
    //             "Bookings are temporarily disabled for this bus (Owner restricted)"
    //         );
    //     }

    //     // ❌ Block booking if BUS is RESTRICTED or REMOVED
    //     if (bus.getStatus() != BusStatus.ACTIVE) {
    //         throw new RuntimeException(
    //             "Bookings are temporarily disabled for this bus"
    //         );
    //     }

    //     /* ================= SEAT AVAILABILITY ================= */

    //     if (trip.getAvailableSeats() <= 0) {
    //         throw new RuntimeException("No seats available for this trip");
    //     }

    //     /* ================= CREATE BOOKING ================= */

    //     booking.setBookingCode(
    //             UUID.randomUUID().toString().substring(0, 8).toUpperCase()
    //     );
    //     booking.setStatus("BOOKED");

    //     // Reduce available seats
    //     trip.setAvailableSeats(trip.getAvailableSeats() - 1);

    //     return bookingRepository.save(booking);
    // }

    /**
     * ✅ CANCEL BOOKING (ALLOWED EVEN IF OWNER IS RESTRICTED)
     */
    // @Transactional
    // public void cancelBooking(Bookings booking) {

    //     if (booking == null || booking.getTrip() == null) {
    //         throw new IllegalArgumentException("Booking or Trip cannot be null");
    //     }

    //     if (!"CANCELLED".equals(booking.getStatus())) {

    //         booking.setStatus("CANCELLED");

    //         Trip trip = booking.getTrip();
    //         trip.setAvailableSeats(trip.getAvailableSeats() + 1);

    //         bookingRepository.save(booking);
    //     }
    // }

    /**
     * Get all bookings
     */
    public List<Bookings> getAllBookings() {
        return bookingRepository.findAll();
    }

    /**
     * Get bookings by user
     */
    public List<Bookings> getBookingsByUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        return bookingRepository.findByUser(user);
    }

    /**
     * Get bookings by bus and date
     */
    public List<Bookings> getBookingsByBusAndDate(Long busId, LocalDate date) {

        if (busId == null || date == null) {
            throw new IllegalArgumentException("Bus ID and Date cannot be null");
        }

        return bookingRepository.findByTrip_Bus_IdAndTravelDate(busId, date);
    }
}
