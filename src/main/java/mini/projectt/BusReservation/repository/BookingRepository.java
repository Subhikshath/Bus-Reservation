package mini.projectt.BusReservation.repository;

import mini.projectt.BusReservation.model.Bookings;
import mini.projectt.BusReservation.model.Bus;
import mini.projectt.BusReservation.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Bookings, Long> {

    // ✅ check if a seat is already booked
    boolean existsByBusAndSeatNumberAndStatus(Bus bus, String seatNumber, String status);

    // ✅ fetch all bookings made by a user
    List<Bookings> findByUser(User user);

    // ✅ fetch active bookings (not cancelled) for a user
    List<Bookings> findByUserAndStatus(User user, String status);

    // ✅ fetch all bookings for a bus
    List<Bookings> findByBus(Bus bus);
}
