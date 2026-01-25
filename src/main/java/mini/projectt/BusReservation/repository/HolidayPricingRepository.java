package mini.projectt.BusReservation.repository;

import mini.projectt.BusReservation.model.pricing.HolidayPricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HolidayPricingRepository
        extends JpaRepository<HolidayPricing, Long> {

    /* ✅ Correct method */
    List<HolidayPricing> findByOwner_Id(Long ownerId);

    /* Used by pricing engine */
    @Query("""
        SELECT h
        FROM HolidayPricing h
        WHERE h.holidayDate = :date
          AND h.active = true
          AND (
                (h.source IS NULL AND h.destination IS NULL)
                OR
                (h.source = :source AND h.destination = :destination)
          )
    """)
    List<HolidayPricing> findApplicableHolidays(
            @Param("date") LocalDate date,
            @Param("source") String source,
            @Param("destination") String destination
    );
}

