package mini.projectt.BusReservation.repository;

import mini.projectt.BusReservation.dto.ownerDTO.OwnerTripAnalyticsDTO;
import mini.projectt.BusReservation.enums.GenderRestriction;
import mini.projectt.BusReservation.enums.TripType;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripSeat;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long>,  JpaSpecificationExecutor<Trip> {


   @EntityGraph(attributePaths = {
    "bus",
    "bus.images"
})
List<Trip> findAll(Specification<Trip> spec);



    boolean existsByBus_IdAndTravelDate(Long busId, LocalDate travelDate);
    boolean existsByBus_IdAndTripType(Long busId, TripType tripType);

    List<Trip> findByBus_IdAndTravelDate(Long busId, LocalDate travelDate);
    List<Trip> findByBus_IdAndTripType(Long busId, TripType tripType);
    List<Trip> findByBus_Id(Long busId);
    List<Trip> findByTripType(TripType tripType);
    List<Trip> findByTripTypeAndTravelDate(TripType tripType, LocalDate travelDate);

    List<Trip> findBySourceAndDestinationAndTravelDate(String source, String destination, LocalDate travelDate);
    List<Trip> findBySourceAndDestinationAndTripType(String source, String destination, TripType tripType);

    void deleteAllByBus_Id(Long busId);

@Query("""
        SELECT COUNT(b)
        FROM Bookings b
        WHERE b.trip.id = :tripId
    """)
    long countBookingsByTripId(Long tripId);

     @Query("""
        SELECT t FROM Trip t
        WHERE t.bus.owner.id = :ownerId
    """)
    List<Trip> findOwnerTrips(Long ownerId);

     List<Trip> findByBusOwnerId(Long ownerId);

    Optional<Trip> findByIdAndBusOwnerId(Long tripId, Long ownerId);

    List<Trip> findByBusId(Long busId);

    long countByBusId(Long busId);

     @Query("""
        SELECT t
        FROM Trip t
        WHERE t.bus.owner.id = :ownerId
    """)
    List<Trip> findTripsByOwner(@Param("ownerId") Long ownerId);
    
    @Query("SELECT t.bus FROM Trip t WHERE t.bus.id = :busId")
    Bus findBus(Long busId);

    
   


    @Query("""
    SELECT b.totalSeats
    FROM Trip t JOIN t.bus b
    WHERE t.id = :tripId AND b.owner.id = :ownerId
""")
int findTotalSeatsByTrip(@Param("tripId") Long tripId,
                         @Param("ownerId") Long ownerId);







}
