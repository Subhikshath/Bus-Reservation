package mini.projectt.BusReservation.service.pricing;

import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.pricing.HolidayPricing;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripInstance;
import mini.projectt.BusReservation.model.trip.TripSeat;
import mini.projectt.BusReservation.repository.HolidayPricingRepository;
import mini.projectt.BusReservation.repository.TripRepository;
import mini.projectt.BusReservation.service.ownerService.TripInstanceService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PricingService {

    private static final double UPPER_LAYER_PCT = 30.0;     // +20%
    private static final double WEEKEND_PCT = 20.0;         // +15%
    private static final double HIGH_OCCUPANCY_PCT = 30.0;  // +30%
    private static final double HIGH_OCCUPANCY_THRESHOLD = 0.80;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private TripInstanceService tripInstanceService;

    @Autowired
    private HolidayPricingRepository holidayPricingRepository;

    @Transactional(readOnly = true)
    public double calculateDynamicPrice(
            Long tripId,
            LocalDate travelDate,
            TripSeat seat,
            LocalDateTime bookingTime
    ) {

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new NoSuchElementException("Trip not found"));

        TripInstance instance =
                tripInstanceService.getOrCreateInstance(trip, travelDate);

        double price = trip.getPrice();

        /* 1️⃣ Upper / Lower seat pricing */
        if ("UPPER".equalsIgnoreCase(seat.getSeatLevel())) {
            price = addPercent(price, UPPER_LAYER_PCT);
        }

        /* 2️⃣ Weekend pricing */
        if (isWeekend(travelDate)) {
            price = addPercent(price, WEEKEND_PCT);
        }

        /* 3️⃣ Holiday pricing (owner-configured) */
        List<HolidayPricing> holidays =
                holidayPricingRepository.findApplicableHolidays(
                        travelDate,
                        trip.getSource(),
                        trip.getDestination()
                );

        for (HolidayPricing h : holidays) {
            price = addPercent(price, h.getSurgePercent());
        }

        /* 4️⃣ Occupancy pricing */
        int totalSeats = trip.getBus().getTotalSeats();
        int remainingSeats = instance.getRemainingSeats();

        if (totalSeats > 0) {
            int booked = totalSeats - remainingSeats;
            double occupancy = (double) booked / totalSeats;

            if (occupancy >= HIGH_OCCUPANCY_THRESHOLD) {
                price = addPercent(price, HIGH_OCCUPANCY_PCT);
            }
        }

        return round(price);
    }

    /* ---------- HELPERS ---------- */

    private double addPercent(double price, double percent) {
        return price + (price * percent / 100.0);
    }

    private boolean isWeekend(LocalDate date) {
        return date.getDayOfWeek() == DayOfWeek.SATURDAY
            || date.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
