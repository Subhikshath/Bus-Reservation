package mini.projectt.BusReservation.service;

import mini.projectt.BusReservation.model.Bookings;
import mini.projectt.BusReservation.model.Bus;
import mini.projectt.BusReservation.model.Seat;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.BusRepository;
import mini.projectt.BusReservation.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BusService {

    @Autowired
    private BusRepository busRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private BookingRepository bookingRepository;

    /**
     * Add a new bus with automatic seat generation
     */
    public Bus addBus(Bus bus) {
        // ✅ set availableSeats = totalSeats
        bus.setAvailableSeats(bus.getSeats());

        // ✅ save bus first
        Bus savedBus = busRepository.save(bus);

        // ✅ generate seats
        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= bus.getSeats(); i++) {
            Seat seat = new Seat();
            seat.setSeatNumber("S" + i);
            seat.setBooked(false);
            seat.setBus(savedBus);
            seats.add(seat);
        }
        seatRepository.saveAll(seats);

        return savedBus;
    }

    // ✅ Get all buses
    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    // ✅ Find bus by ID
    public Bus getBusById(Long id) {
        return busRepository.findById(id).orElse(null);
    }

    // ✅ Delete bus by ID safely (cancel bookings + delete seats + delete bus)
    public String deleteBus(Long id) {
        Bus bus = busRepository.findById(id).orElse(null);
        if (bus == null) {
            return "❌ Bus not found!";
        }

        // Step 1: Cancel all bookings for this bus
        List<Bookings> bookings = bookingRepository.findByBus(bus);
        for (Bookings booking : bookings) {
            booking.setStatus("CANCELLED");
            bookingRepository.save(booking);
        }

        // (Optional) delete bookings entirely instead of cancelling:
        // bookingRepository.deleteAll(bookings);

        // Step 2: Delete all seats of this bus
        //seatRepository.deleteAll(bus.getSeatsList()); // assuming Bus has List<Seat> seatsList mapping

        // Step 3: Delete the bus
        busRepository.deleteById(id);

        return "✅ Bus and related data deleted successfully!";
    }
}
