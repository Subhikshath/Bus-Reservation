package mini.projectt.BusReservation.service;

import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripInstance;
import mini.projectt.BusReservation.model.trip.TripSeat;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.TripRepository;
import mini.projectt.BusReservation.service.ownerService.TripInstanceService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private TripInstanceService tripInstanceService;

    @Autowired
    private BookingRepository bookingRepository;

  @Transactional(readOnly = true)
public double calculateDynamicPrice(
        Long tripId,
        LocalDate travelDate,
        TripSeat seat,
        LocalDateTime bookingTime
) {

    if (tripId == null || travelDate == null || seat == null) {
        throw new IllegalArgumentException("Invalid pricing inputs");
    }

    /* -------- Trip & Instance -------- */
    Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new NoSuchElementException("Trip not found"));

    TripInstance instance =
            tripInstanceService.getOrCreateInstance(trip, travelDate);

    double price = trip.getPrice();

    /* -------- 1️⃣ Seat level surcharge -------- */
    if ("UPPER".equalsIgnoreCase(seat.getSeatLevel())) {
        price *= pctToMultiplier(UPPER_LAYER_SURCHARGE_PCT);
    }

    /* -------- 2️⃣ Weekend surcharge -------- */
    if (isWeekend(travelDate)) {
        price *= pctToMultiplier(WEEKEND_SURCHARGE_PCT);
    }

    /* -------- 3️⃣ Occupancy surcharge (INSTANCE BASED ✅) -------- */
    int totalSeats = instance.getAvailableSeats();
    int remainingSeats = instance.getRemainingSeats();

    if (totalSeats > 0) {
        int bookedSeats = totalSeats - remainingSeats;
        double occupancy = (double) bookedSeats / totalSeats;

        if (occupancy >= 0.80) {
            price *= pctToMultiplier(OCCUPANCY_SURCHARGE_PCT);
        }
    }

    /* -------- FINAL PRICE -------- */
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
