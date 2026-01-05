package mini.projectt.BusReservation.controller.ownerController;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.ownerDTO.*;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.security.CustomUserDetails;
import mini.projectt.BusReservation.service.ownerService.*;


@RestController
@RequestMapping("/owner/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_OWNER')")
public class OwnerDashboardController {

    // ✅ FIXED: correct service type
    private final OwnerBusService busService;
    private final OwnerTripService tripService;
    private final OwnerBookingAnalyticsService bookingAnalyticsService;
    private final OwnerEarningsService earningsService;
    private final OwnerOccupancyService occupancyService;
    private final OwnerUserAnalyticsService userAnalyticsService;
    private final OwnerAlertService alertService;
    private final OwnerRequestTrackingService requestTrackingService;
    // private final TripSummaryDTO tripSummaryDTO;

    // ✅ FIXED: correct Authentication import
   private Long ownerId(Authentication auth) {
    CustomUserDetails cud = (CustomUserDetails) auth.getPrincipal();
    return cud.getUser().getId();
}



    /* ================= BUS ================= */

   @GetMapping("/buses")
public List<OwnerBusDTO> buses(
        @AuthenticationPrincipal CustomUserDetails user) {

    return busService.getAllBuses(user.getUser().getId());
}


    @GetMapping("/buses/{busId}")
    public OwnerBusAnalyticsDTO busAnalytics(
            @PathVariable Long busId, Authentication auth) {
        return busService.getBusAnalytics(ownerId(auth), busId);
    }

    @PatchMapping("/buses/{busId}/status")
    public void updateBusStatus(
            @PathVariable Long busId,
            @RequestParam boolean active,
            Authentication auth) {
        busService.updateBusStatus(ownerId(auth), busId, active);
    }

    @GetMapping("/buses/{busId}/compliance")
    public OwnerComplianceDTO compliance(
            @PathVariable Long busId, Authentication auth) {
        return busService.getCompliance(ownerId(auth), busId);
    }

    /* ================= TRIPS ================= */

@GetMapping("/trips")
public List<TripSummaryDTO> trips(Authentication auth) {
    return tripService.getTrips(ownerId(auth));
}




    @GetMapping("/trips/{tripId}/analytics")
    public OwnerTripAnalyticsDTO tripAnalytics(
            @PathVariable Long tripId, Authentication auth) {
        return tripService.tripAnalytics(ownerId(auth), tripId);
    }

    @GetMapping("/trips/{tripId}/cancellations")
public List<OwnerCancellationDTO> cancellations(
        @PathVariable Long tripId, Authentication auth) {
    return tripService.tripCancellations(ownerId(auth), tripId);
}


    /* ================= BOOKINGS ================= */

    @GetMapping("/bookings")
public List<OwnerBookingDTO> bookings(Authentication auth) {
    return bookingAnalyticsService.allBookings(ownerId(auth));
}


    @GetMapping("/analytics/booking-ratio")
    public OwnerBookingRatioDTO bookingRatio(Authentication auth) {
        return bookingAnalyticsService.bookingRatio(ownerId(auth));
    }

    @GetMapping("/analytics/seat-holds")
    public List<Bookings> seatHolds(Authentication auth) {
        return bookingAnalyticsService.seatHolds(ownerId(auth));
    }

    @GetMapping("/analytics/cancel-reasons")
    public List<Object[]> cancelReasons(Authentication auth) {
        return bookingAnalyticsService.cancelReasons(ownerId(auth));
    }

    /* ================= EARNINGS ================= */

   

@GetMapping("/earnings/day")
public double dailyEarnings(
        @RequestParam String date,
        Authentication auth) {

    LocalDate parsedDate = LocalDate.parse(date); // yyyy-MM-dd
    return earningsService.daily(ownerId(auth), parsedDate);
}


    @GetMapping("/earnings/month")
    public double monthlyEarnings(
            @RequestParam int year,
            @RequestParam int month,
            Authentication auth) {
        return earningsService.monthly(ownerId(auth), year, month);
    }

    @GetMapping("/earnings/year")
    public double yearlyEarnings(
            @RequestParam int year, Authentication auth) {
        return earningsService.yearly(ownerId(auth), year);
    }
@GetMapping("/earnings/bus/{busId}")
public double earningsByBus(
        @PathVariable Long busId,
        Authentication auth) {

    return earningsService.byBus(ownerId(auth), busId);
}


    @GetMapping("/earnings/trip/{tripId}")
    public double earningsByTrip(
            @PathVariable Long tripId, Authentication auth) {
        return earningsService.byTrip(ownerId(auth), tripId);
    }

    /* ================= OCCUPANCY ================= */

    @GetMapping("/occupancy/trip/{tripId}")
    public OwnerOccupancyDTO tripOccupancy(
            @PathVariable Long tripId, Authentication auth) {
        return occupancyService.tripOccupancy(ownerId(auth), tripId);
    }

    @GetMapping("/occupancy/bus/{busId}")
    public OwnerOccupancyDTO busOccupancy(
            @PathVariable Long busId, Authentication auth) {
        return occupancyService.busOccupancy(ownerId(auth), busId);
    }

    /* ================= USERS & ROUTES ================= */

    @GetMapping("/users/{userId}/booking-history")
    public List<OwnerUserBookingDTO> userHistory(
            @PathVariable Long userId, Authentication auth) {
        return userAnalyticsService.userBookingHistory(ownerId(auth), userId);
    }

    @GetMapping("/analytics/repeat-users")
    public List<OwnerUserBookingDTO> repeatUsers(Authentication auth) {
        return userAnalyticsService.repeatUsers(ownerId(auth));
    }

    @GetMapping("/analytics/routes")
    public List<OwnerRouteAnalyticsDTO> routes(Authentication auth) {
        return userAnalyticsService.routePopularity(ownerId(auth));
    }

    /* ================= ALERTS ================= */

    @GetMapping("/alerts")
    public List<OwnerAlertDTO> alerts(Authentication auth) {
        return alertService.alerts(ownerId(auth));
    }

    /* ================= REQUESTS ================= */

    @GetMapping("/bus-requests")
    public List<OwnerRequestDTO> busRequests(Authentication auth) {
        return requestTrackingService.busRequests(ownerId(auth));
    }

    @GetMapping("/trip-requests")
    public List<OwnerRequestDTO> tripRequests(Authentication auth) {
        return requestTrackingService.tripRequests(ownerId(auth));
    }

    @GetMapping("/bus-update-requests")
    public List<OwnerRequestDTO> busUpdateRequests(Authentication auth) {
        return requestTrackingService.busUpdateRequests(ownerId(auth));
    }
}
