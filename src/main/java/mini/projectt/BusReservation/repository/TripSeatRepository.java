package mini.projectt.BusReservation.repository;

import jakarta.persistence.LockModeType;
import mini.projectt.BusReservation.enums.GenderRestriction;
import mini.projectt.BusReservation.enums.SeatStatus;
import mini.projectt.BusReservation.model.trip.TripSeat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TripSeatRepository extends JpaRepository<TripSeat, Long> {

    /* ================= BASIC FETCH ================= */

    List<TripSeat> findByTrip_Id(Long tripId);

    List<TripSeat> findByTrip_IdAndStatus(Long tripId, SeatStatus status);

    Optional<TripSeat> findByTrip_IdAndSeatNumber(Long tripId, String seatNumber);

    /* ================= LOCKING (HOLD / BOOK) ================= */

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ts
        FROM TripSeat ts
        WHERE ts.trip.id = :tripId
          AND ts.seatNumber = :seatNumber
    """)
    Optional<TripSeat> findByTripIdAndSeatNumberForUpdate(
            @Param("tripId") Long tripId,
            @Param("seatNumber") String seatNumber
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ts
        FROM TripSeat ts
        WHERE ts.trip.id = :tripId
          AND ts.seatNumber IN :seatNumbers
    """)
    List<TripSeat> findByTripIdAndSeatNumberInForUpdate(
            @Param("tripId") Long tripId,
            @Param("seatNumbers") List<String> seatNumbers
    );

    /* ================= HOLD / STATUS ================= */

    List<TripSeat> findByHoldUserId(Long userId);

    List<TripSeat> findByTrip_IdAndHoldUserId(Long tripId, Long userId);

    List<TripSeat> findByStatus(SeatStatus status);

    /* ================= ADMIN / CLEANUP ================= */

    @Modifying
    @Transactional
    void deleteAllByTrip_Id(Long tripId);

    // Optional: fetch expired holds (for logging / audits)
    @Query("""
        SELECT ts
        FROM TripSeat ts
        WHERE ts.status = :heldStatus
          AND ts.holdExpiry <= :now
    """)
    List<TripSeat> findExpiredHolds(
            @Param("heldStatus") SeatStatus heldStatus,
            @Param("now") LocalDateTime now
    );

    // ✅ BULK RELEASE (MAIN METHOD USED)
    @Modifying
    @Transactional
    @Query("""
        UPDATE TripSeat ts
        SET ts.status = :availableStatus,
            ts.holdUserId = null,
            ts.holdExpiry = null,
            ts.genderHold = null,
            ts.protectedByBookingId = null
        WHERE ts.status = :heldStatus
          AND ts.holdExpiry <= :now
    """)
    int releaseExpiredHolds(
            @Param("heldStatus") SeatStatus heldStatus,
            @Param("availableStatus") SeatStatus availableStatus,
            @Param("now") LocalDateTime now
    );

    /* ================= NEARBY SEATS ================= */

    @Query("""
        SELECT ts
        FROM TripSeat ts
        WHERE ts.trip.id = :tripId
          AND ts.seatNumber IN :seatNumbers
    """)
    List<TripSeat> findNearbySeats(
            @Param("tripId") Long tripId,
            @Param("seatNumbers") List<String> seatNumbers
    );


    @Query("""
    SELECT ts FROM TripSeat ts
    WHERE ts.trip.id = :tripId AND ts.status = 'BOOKED'
""")
    List<TripSeat> forceFindBooked(@Param("tripId") Long tripId);



List<TripSeat> findByGenderRestrictionAndRestrictionUnlockAtBefore(
        GenderRestriction genderRestriction,
        LocalDateTime time
);

@Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ts FROM TripSeat ts
        WHERE ts.tripInstance.id = :instanceId
        AND ts.seatNumber = :seatNumber
    """)
    Optional<TripSeat> findByInstanceAndSeatForUpdate(
        Long instanceId,
        String seatNumber
    );


}
