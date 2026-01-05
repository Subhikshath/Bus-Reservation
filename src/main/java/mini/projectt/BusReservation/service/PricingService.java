package mini.projectt.BusReservation.service;

import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripSeat;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.TripRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class PricingService {

    private static final double UPPER_LAYER_SURCHARGE_PCT = 1.20;   // 1.20%
    private static final double WEEKEND_SURCHARGE_PCT = 1.30;       // 1.30%
    private static final double OCCUPANCY_SURCHARGE_PCT = 1.30;     // 1.30%

    // Example of predefined holidays (you can expand or fetch from DB)
    private static final Set<LocalDate> HOLIDAYS = new HashSet<>(Arrays.asList(
            LocalDate.of(2025, 1, 1),   // New Year
            LocalDate.of(2025, 8, 15),  // Independence Day
            LocalDate.of(2025, 10, 2)   // Gandhi Jayanti
    ));

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private BookingRepository bookingRepository;

    public double calculateDynamicPrice(Long tripId, TripSeat seat, LocalDateTime bookingTime) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new NoSuchElementException("Trip not found"));

        double basePrice = trip.getPrice();
        double price = basePrice;

        // 1️⃣ Layer surcharge
        if ("UPPER".equalsIgnoreCase(seat.getSeatLevel())) {
            price *= pctToMultiplier(UPPER_LAYER_SURCHARGE_PCT); // 1.012 multiplier if 1.20%
        }

        // 2️⃣ Weekend surcharge
        LocalDate tripDate = trip.getTravelDate() != null ? trip.getTravelDate() : LocalDate.now();
        if (isWeekend(tripDate)) {
            price *= pctToMultiplier(WEEKEND_SURCHARGE_PCT);
        }

        // 3️⃣ Occupancy surcharge
        long bookedCount = bookingRepository.countBookedSeatsByTripId(tripId);
        int totalSeats = trip.getAvailableSeats();
        if (totalSeats > 0) {
            double occupancy = (double) bookedCount / (double) totalSeats;
            if (occupancy >= 0.8) { // 80% booked
                price *= pctToMultiplier(OCCUPANCY_SURCHARGE_PCT);
            }
        }

        // 4️⃣ Holiday surcharge (optional)
        if (isHoliday(tripDate)) {
            price *= pctToMultiplier(1.50); // 1.50% extra for holidays
        }

        // Round to 2 decimals
        return Math.round(price * 100.0) / 100.0;
    }

    private double pctToMultiplier(double pct) {
        // Converts percent to multiplier → 1.20% => 1.012
        return 1 + (pct / 100.0);
    }

    private boolean isWeekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    private boolean isHoliday(LocalDate date) {
        return HOLIDAYS.contains(date);
    }
}
