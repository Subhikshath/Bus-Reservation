package mini.projectt.BusReservation.service;

import mini.projectt.BusReservation.model.Bookings;
import mini.projectt.BusReservation.model.User;
import mini.projectt.BusReservation.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookingsService {

    @Autowired
    private BookingRepository bookingRepository;

    // ✅ Create new booking
    public Bookings createBooking(Bookings bookings) {
        // Set status as BOOKED
        bookings.setStatus("BOOKED");

        // Save the booking
        return bookingRepository.save(bookings);
    }

    // ✅ Get all bookings
    public List<Bookings> getAllBookings() {
        return bookingRepository.findAll();
    }

    // ✅ Get bookings by User entity
    public List<Bookings> getBookingsByUser(User user) {
        return bookingRepository.findByUser(user);
    }

    // ✅ Cancel booking by ID
    public void cancelBooking(Long id) {
        Bookings booking = bookingRepository.findById(id).orElse(null);
        if (booking != null) {
            // Set status as CANCELLED
            booking.setStatus("CANCELLED");

            // Update the booking instead of deleting
            bookingRepository.save(booking);
        }
    }
}
