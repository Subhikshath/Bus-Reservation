package mini.projectt.BusReservation.repository.ownerRepository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripInstance;

public interface TripInstanceRepository
        extends JpaRepository<TripInstance, Long> {

    Optional<TripInstance> findByTripAndTravelDate(
            Trip trip,
            LocalDate travelDate
    );
    
}
