package mini.projectt.BusReservation.repository;

import mini.projectt.BusReservation.dto.ownerDTO.CancelReasonStatsDTO;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerRouteAnalyticsDTO;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerUserBookingDTO;
import mini.projectt.BusReservation.dto.userDTO.UserRouteAnalyticsDTO;
import mini.projectt.BusReservation.dto.userDTO.UserTripDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.model.trip.Trip;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Bookings, Long> {

    /* ================= BASIC ================= */

    boolean existsByTripAndSeatNumberAndStatus(
            Trip trip,
            String seatNumber,
            String status
    );

    List<Bookings> findByUser(User user);

    List<Bookings> findByUserAndStatus(User user, String status);

    List<Bookings> findByTrip(Trip trip);

    List<Bookings> findByTrip_Bus_IdAndTravelDate(
            Long busId,
            LocalDate travelDate
    );

    List<Bookings> findByBookingCode(String bookingCode);

    List<Bookings> findAllByBookingCode(String bookingCode);

    Optional<Bookings> findByTrip_IdAndSeatNumber(
            Long tripId,
            String seatNumber
    );

     Optional<Bookings> findByBookingCodeAndSeatNumber(
            String bookingCode,
            String seatNumber
    );

     

    List<Bookings> findByStatus(String status);

    /* ================= USER ================= */

    @Query("""
        SELECT b.seatNumber
        FROM Bookings b
        WHERE b.user.id = :userId
        ORDER BY b.id DESC
    """)
    List<String> findSeatsByUserId(@Param("userId") Long userId);

    @Query("""
        SELECT b
        FROM Bookings b
        WHERE b.user.id = :userId
          AND b.status = 'BOOKED'
    """)
    List<Bookings> findBookedSeatsByUserId(@Param("userId") Long userId);

    /* ================= OWNER ================= */

    @Query("""
        SELECT b
        FROM Bookings b
        WHERE b.trip.bus.owner.id = :ownerId
    """)
    List<Bookings> findByOwnerId(@Param("ownerId") Long ownerId);

  

    /* ================= COUNT ================= */

    @Query("""
        SELECT COUNT(b)
        FROM Bookings b
        WHERE b.trip.id = :tripId
          AND b.status = 'BOOKED'
    """)
    long countBookedSeatsByTripId(@Param("tripId") Long tripId);

    @Query("""
        SELECT COUNT(b)
        FROM Bookings b
        WHERE b.trip.bus.owner.id = :ownerId
          AND b.status = 'CONFIRMED'
    """)
    long countConfirmed(@Param("ownerId") Long ownerId);

    @Query("""
        SELECT COUNT(b)
        FROM Bookings b
        WHERE b.trip.bus.owner.id = :ownerId
          AND b.status = 'CANCELLED'
    """)
    long countCancelled(@Param("ownerId") Long ownerId);

    @Query("""
        SELECT COUNT(b)
        FROM Bookings b
        WHERE b.trip.bus.owner.id = :ownerId
          AND b.status = 'HOLD'
    """)
    long countHold(@Param("ownerId") Long ownerId);

    @Query("""
        SELECT COUNT(b)
        FROM Bookings b
        WHERE b.trip.id = :tripId
          AND b.status = 'CONFIRMED'
    """)
    long countConfirmedByTrip(@Param("tripId") Long tripId);

    @Query("""
        SELECT COUNT(b)
        FROM Bookings b
        WHERE b.trip.id = :tripId
          AND b.status = 'CANCELLED'
    """)
    long countCancelledByTrip(@Param("tripId") Long tripId);

    @Query("""
        SELECT COUNT(b)
        FROM Bookings b
        WHERE b.trip.bus.id = :busId
          AND b.status = 'CONFIRMED'
    """)
    long countConfirmedByBus(@Param("busId") Long busId);

    @Query("""
        SELECT COUNT(b)
        FROM Bookings b
        WHERE b.trip.bus.id = :busId
          AND b.status = 'CANCELLED'
    """)
    long countCancelledByBus(@Param("busId") Long busId);

    /* ================= REVENUE ================= */

    @Query("""
        SELECT COALESCE(SUM(b.price),0)
        FROM Bookings b
        WHERE b.trip.bus.id = :busId
          AND b.status = 'CONFIRMED'
    """)
    Double sumConfirmedRevenueByBus(@Param("busId") Long busId);

    @Query("""
        SELECT COALESCE(SUM(b.price),0)
        FROM Bookings b
        WHERE b.trip.id = :tripId
          AND b.status = 'CONFIRMED'
    """)
    Double sumConfirmedRevenueByTrip(@Param("tripId") Long tripId);

    /* ================= ANALYTICS ================= */

    @Query("""
        SELECT b
        FROM Bookings b
        WHERE b.trip.bus.owner.id = :ownerId
          AND b.status = 'HOLD'
    """)
    List<Bookings> findHoldBookings(@Param("ownerId") Long ownerId);

    @Query("""
        SELECT b.cancelReason, COUNT(b)
        FROM Bookings b
        WHERE b.trip.bus.owner.id = :ownerId
          AND b.status = 'CANCELLED'
        GROUP BY b.cancelReason
    """)
    List<Object[]> groupCancelReasons(@Param("ownerId") Long ownerId);

   @Query("""
        SELECT new mini.projectt.BusReservation.dto.ownerDTO.OwnerRouteAnalyticsDTO(
            CONCAT(t.source, ' → ', t.destination),
            COUNT(b)
        )
        FROM Bookings b
        JOIN b.trip t
        WHERE t.bus.owner.id = :ownerId
        GROUP BY t.source, t.destination
    """)
    List<OwnerRouteAnalyticsDTO> routePopularity(@Param("ownerId") Long ownerId);

    @Query("""
        SELECT new mini.projectt.BusReservation.dto.ownerDTO.OwnerUserBookingDTO(
            b.user.id, COUNT(b)
        )
        FROM Bookings b
        WHERE b.trip.bus.owner.id = :ownerId
        GROUP BY b.user.id
        HAVING COUNT(b) > 1
    """)
    List<OwnerUserBookingDTO> repeatUsers(@Param("ownerId") Long ownerId);

    @Query("""
        SELECT new mini.projectt.BusReservation.dto.ownerDTO.OwnerUserBookingDTO(
            b.user.id, COUNT(b)
        )
        FROM Bookings b
        WHERE b.trip.bus.owner.id = :ownerId
          AND b.user.id = :userId
        GROUP BY b.user.id
    """)
    List<OwnerUserBookingDTO> findUserBookings(
            @Param("ownerId") Long ownerId,
            @Param("userId") Long userId
    );

    long countByTrip_Id(Long tripId);

    @Query("SELECT COUNT(b) FROM Bookings b WHERE b.trip.bus.id=:busId")
long countByBus(Long busId);

@Query("""
    SELECT COALESCE(SUM(b.price), 0)
    FROM Bookings b
    WHERE b.trip.bus.owner.id = :ownerId
      AND b.bookingTime >= :start
      AND b.bookingTime < :end
      AND b.status = 'CONFIRMED'
""")
Double sumRevenueByDate(
        @Param("ownerId") Long ownerId,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
);


@Query("""
    SELECT COALESCE(SUM(b.price), 0)
    FROM Bookings b
    WHERE b.trip.bus.owner.id = :ownerId
      AND b.bookingTime BETWEEN :start AND :end
      AND b.status = 'CONFIRMED'
""")
Double sumRevenueBetween(
        @Param("ownerId") Long ownerId,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
);

@Query("""
    SELECT COALESCE(SUM(b.price),0)
    FROM Bookings b
    WHERE b.trip.id = :tripId
      AND b.trip.bus.owner.id = :ownerId
      AND b.status = 'CONFIRMED'
""")
Double sumConfirmedRevenueByTripAndOwner(
        @Param("ownerId") Long ownerId,
        @Param("tripId") Long tripId
);

@Query("""
    SELECT b FROM Bookings b
    WHERE b.trip.bus.owner.id = :ownerId
""")
List<Bookings> findOwnerBookings(@Param("ownerId") Long ownerId);


@Query("""
    SELECT COUNT(b) FROM Bookings b
    WHERE b.trip.bus.owner.id = :ownerId
    AND b.status = :status
""")
long countByStatus(
    @Param("ownerId") Long ownerId,
    @Param("status") String status
);

@Query("""
    SELECT COALESCE(SUM(b.price), 0)
    FROM Bookings b
    WHERE b.trip.bus.owner.id = :ownerId
    AND b.status = 'CONFIRMED'
""")
Double confirmedRevenue(@Param("ownerId") Long ownerId);




 @Query("""
        SELECT b
        FROM Bookings b
        WHERE b.trip.bus.owner.id = :ownerId
    """)
    List<Bookings> findByOwner(@Param("ownerId") Long ownerId);


@Query("""
    SELECT b
    FROM Bookings b
    WHERE b.trip.id = :tripId
      AND b.trip.bus.owner.id = :ownerId
      AND b.status = 'CANCELLED'
""")
List<Bookings> findCancelledByTripAndOwner(
        @Param("ownerId") Long ownerId,
        @Param("tripId") Long tripId
);

@Query("""
    SELECT new mini.projectt.BusReservation.dto.ownerDTO.CancelReasonStatsDTO(
        b.cancelReason, COUNT(b)
    )
    FROM Bookings b
    WHERE b.trip.bus.owner.id = :ownerId
    GROUP BY b.cancelReason
""")
List<CancelReasonStatsDTO> cancelReasonStats(@Param("ownerId") Long ownerId);


  /* ================= WEEKLY ANALYTICS ================= */
    @Query("""
        SELECT new map(
            COUNT(b.id) as trips,
            COUNT(b.seatNumber) as tickets,
            SUM(b.price) as totalSpent
        )
        FROM Bookings b
        WHERE b.user.id = :userId
          AND b.bookingDate >= :startDate
    """)
    Map<String, Object> weeklyAnalytics(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate
    );

    /* ================= MONTHLY ANALYTICS ================= */
    @Query("""
        SELECT new map(
            COUNT(b.id) as trips,
            COUNT(b.seatNumber) as tickets,
            SUM(b.price) as totalSpent
        )
        FROM Bookings b
        WHERE b.user.id = :userId
          AND MONTH(b.bookingDate) = MONTH(CURRENT_DATE)
          AND YEAR(b.bookingDate) = YEAR(CURRENT_DATE)
    """)
    Map<String, Object> monthlyAnalytics(@Param("userId") Long userId);

    /* ================= YEARLY ANALYTICS ================= */
    @Query("""
        SELECT new map(
            COUNT(b.id) as trips,
            COUNT(b.seatNumber) as tickets,
            SUM(b.price) as totalSpent
        )
        FROM Bookings b
        WHERE b.user.id = :userId
          AND YEAR(b.bookingDate) = YEAR(CURRENT_DATE)
    """)
    Map<String, Object> yearlyAnalytics(@Param("userId") Long userId);






@Query("SELECT COUNT(DISTINCT b.trip.id) FROM Bookings b WHERE b.user.id = :userId")
long countTripsByUser(Long userId);

@Query("SELECT COUNT(b.id) FROM Bookings b WHERE b.user.id = :userId")
long countTicketsByUser(Long userId);

@Query("SELECT COALESCE(SUM(b.price), 0) FROM Bookings b WHERE b.user.id = :userId")
double sumAmountByUser(Long userId);

@Query("""
    SELECT COUNT(b.id)
    FROM Bookings b
    WHERE b.user.id = :userId
      AND b.status = 'CANCELLED'
""")
long countCancelledByUser(Long userId);


@Query("""
    SELECT new mini.projectt.BusReservation.dto.userDTO.UserRouteAnalyticsDTO(
        b.trip.source,
        b.trip.destination,
        COUNT(DISTINCT b.trip.id),
        COUNT(b.id),
        COALESCE(SUM(b.price), 0)
    )
    FROM Bookings b
    WHERE b.user.id = :userId
      AND b.status = 'BOOKED'
    GROUP BY b.trip.source, b.trip.destination
""")
List<UserRouteAnalyticsDTO> routeAnalyticsByUser(@Param("userId") Long userId);

@Query("""
    SELECT COALESCE(SUM(b.price), 0)
    FROM Bookings b
    WHERE b.user.id = :userId
      AND b.bookingDate >= :fromDate
      AND b.status = 'BOOKED'
""")
double sumAmountFromDate(
        @Param("userId") Long userId,
        @Param("fromDate") LocalDate fromDate
);


@Query("""
    SELECT COUNT(b.id)
    FROM Bookings b
    WHERE b.user.id = :userId
      AND b.bookingDate >= :fromDate
      AND b.status = 'BOOKED'
""")
long countTicketsFromDate(
        @Param("userId") Long userId,
        @Param("fromDate") LocalDate fromDate
);

@Query("""
    SELECT COUNT(DISTINCT b.trip.id)
    FROM Bookings b
    WHERE b.user.id = :userId
      AND b.bookingDate >= :fromDate
      AND b.status = 'BOOKED'
""")
long countTripsFromDate(
        @Param("userId") Long userId,
        @Param("fromDate") LocalDate fromDate
);


@Query("""
    SELECT new mini.projectt.BusReservation.dto.userDTO.UserTripDTO(
        b.bookingCode,
        b.trip.source,
        b.trip.destination,
        b.travelDate,
        b.seatNumber,
        b.price,
        b.status
    )
    FROM Bookings b
    WHERE b.user.id = :userId
      AND b.bookingCode NOT IN (
          SELECT v.bookingCode
          FROM UserTripVisibility v
          WHERE v.userId = :userId
            AND v.deleted = true
      )
    ORDER BY b.travelDate DESC
""")
List<UserTripDTO> findVisibleTrips(@Param("userId") Long userId);


Optional<Bookings> findFirstByBookingCode(String bookingCode);



}
