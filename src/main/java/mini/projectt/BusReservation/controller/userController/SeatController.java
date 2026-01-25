package mini.projectt.BusReservation.controller.userController;

import mini.projectt.BusReservation.dto.adminDTO.TripSeatResponseDTO;
import mini.projectt.BusReservation.model.trip.TripSeat;
import mini.projectt.BusReservation.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seats")
public class SeatController {

    @Autowired
    private SeatService seatService;

    /* ---------------- BASIC FETCH ---------------- */
    @GetMapping
    public ResponseEntity<List<TripSeat>> getAllSeats() {
        return ResponseEntity.ok(seatService.getAllSeats());
    }

    @GetMapping("/trip/{tripId}")
    public ResponseEntity<?> getSeatsByTrip(@PathVariable Long tripId) {
        try {
            if (tripId == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid tripId"));
            }
            List<TripSeatResponseDTO> seats = seatService.getSeatsByTrip(tripId);
            return ResponseEntity.ok(seats);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error fetching seats: " + e.getMessage()));
        }
    }

    @GetMapping("/available/{tripId}")
    public ResponseEntity<?> getAvailableSeats(@PathVariable Long tripId) {
        try {
            if (tripId == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid tripId"));
            }
            List<TripSeatResponseDTO> seats = seatService.getAvailableSeatsByTrip(tripId);
            return ResponseEntity.ok(seats);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error fetching available seats: " + e.getMessage()));
        }
    }

    @GetMapping("/booked/{tripId}")
    public ResponseEntity<?> getBookedSeats(@PathVariable Long tripId) {
        try {
            if (tripId == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid tripId"));
            }
            List<TripSeatResponseDTO> seats = seatService.getBookedSeatsByTrip(tripId);
            return ResponseEntity.ok(seats);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error fetching booked seats: " + e.getMessage()));
        }
    }

    /* ---------------- HOLD ---------------- */
   @PostMapping("/hold")
    public ResponseEntity<Map<String, Object>> holdSeat(
            @RequestBody Map<String, Object> request
    ) {
        try {
            Long tripId = ((Number) request.get("tripId")).longValue();
            LocalDate travelDate = LocalDate.parse(request.get("travelDate").toString());
            String seatNumber = request.get("seatNumber").toString();
            Long userId = ((Number) request.get("userId")).longValue();
            String gender = request.getOrDefault("gender", "N").toString();

            return ResponseEntity.ok(
                    seatService.holdSeat(tripId, travelDate, seatNumber, userId, gender)
            );
        } catch (Exception e) {
            return ResponseEntity.status(500).body(
                    Map.of("success", false, "message", e.getMessage())
            );
        }
    }

  @PostMapping("/hold-multiple")
public ResponseEntity<Map<String, Object>> holdMultipleSeats(
        @RequestBody Map<String, Object> request
) {
    try {
        if (request == null
                || !request.containsKey("tripId")
                || !request.containsKey("travelDate")
                || !request.containsKey("seatNumbers")
                || !request.containsKey("userId")) {

            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Missing required fields: tripId, travelDate, seatNumbers, userId"
            ));
        }

        Long tripId = ((Number) request.get("tripId")).longValue();
        LocalDate travelDate = LocalDate.parse(request.get("travelDate").toString());
        List<String> seatNumbers = (List<String>) request.get("seatNumbers");
        Long userId = ((Number) request.get("userId")).longValue();
        String gender = request.containsKey("gender")
                ? request.get("gender").toString()
                : "N";

        return ResponseEntity.ok(
                seatService.holdMultipleSeats(
                        tripId,
                        travelDate,   // ✅ CRITICAL
                        seatNumbers,
                        userId,
                        gender
                )
        );

    } catch (Exception e) {
        return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "Error holding multiple seats: " + e.getMessage()
        ));
    }
}


   @PostMapping("/hold-group")
public ResponseEntity<Map<String, Object>> holdSeatGroup(
        @RequestBody Map<String, Object> request
) {
    try {
        if (request == null
                || !request.containsKey("tripId")
                || !request.containsKey("travelDate")
                || !request.containsKey("groupName")
                || !request.containsKey("userId")) {

            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Missing required fields: tripId, travelDate, groupName, userId"
            ));
        }

        Long tripId = ((Number) request.get("tripId")).longValue();
        LocalDate travelDate = LocalDate.parse(request.get("travelDate").toString());
        String groupName = request.get("groupName").toString();
        Long userId = ((Number) request.get("userId")).longValue();
        int minutes = request.containsKey("minutes")
                ? ((Number) request.get("minutes")).intValue()
                : 5;

        return ResponseEntity.ok(
                seatService.holdSeatGroup(
                        tripId,
                        travelDate,   // ✅ CRITICAL
                        groupName,
                        userId,
                        minutes
                )
        );

    } catch (Exception e) {
        return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "Error holding seat group: " + e.getMessage()
        ));
    }
}


    /* ---------------- BOOK ---------------- */
   @PostMapping("/book")
public ResponseEntity<Map<String, Object>> bookSeat(
        @RequestBody Map<String, Object> request
) {
    try {
        if (request == null
                || !request.containsKey("tripId")
                || !request.containsKey("travelDate")
                || !request.containsKey("seatNumber")
                || !request.containsKey("userId")) {

            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Missing required fields: tripId, travelDate, seatNumber, userId"
            ));
        }

        Long tripId = ((Number) request.get("tripId")).longValue();
        LocalDate travelDate =
                LocalDate.parse(request.get("travelDate").toString());
        String seatNumber = request.get("seatNumber").toString();
        Long userId = ((Number) request.get("userId")).longValue();
        String gender = request.containsKey("gender")
                ? request.get("gender").toString()
                : "N";

        Map<String, Object> response =
                seatService.bookSeat(
                        tripId,
                        travelDate,
                        seatNumber,
                        userId,
                        gender
                );

        if (Boolean.FALSE.equals(response.get("success"))) {
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);

    } catch (Exception e) {
        return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "Error booking seat: " + e.getMessage()
        ));
    }
}


  @PostMapping("/book-multiple")
public ResponseEntity<Map<String, Object>> bookMultipleSeats(
        @RequestBody Map<String, Object> request
) {
    try {
        if (request == null
                || !request.containsKey("tripId")
                || !request.containsKey("travelDate")
                || !request.containsKey("seatNumbers")
                || !request.containsKey("userId")) {

            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message",
                    "Missing required fields: tripId, travelDate, seatNumbers, userId"
            ));
        }

        Long tripId = ((Number) request.get("tripId")).longValue();
        LocalDate travelDate =
                LocalDate.parse(request.get("travelDate").toString());
        List<String> seatNumbers =
                (List<String>) request.get("seatNumbers");
        Long userId = ((Number) request.get("userId")).longValue();

        Map<String, Object> response =
                seatService.bookMultipleSeats(
                        tripId, travelDate, seatNumbers, userId
                );

        if (Boolean.FALSE.equals(response.get("success"))) {
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);

    } catch (Exception e) {
        return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "Error booking multiple seats: " + e.getMessage()
        ));
    }
}


   @PostMapping("/book-group")
public ResponseEntity<Map<String, Object>> bookSeatGroup(
        @RequestBody Map<String, Object> request) {

    try {
        if (request == null
                || !request.containsKey("tripId")
                || !request.containsKey("travelDate")
                || !request.containsKey("groupName")
                || !request.containsKey("userId")) {

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "message",
                            "Missing required fields: tripId, travelDate, groupName, userId"
                    )
            );
        }

        Long tripId = ((Number) request.get("tripId")).longValue();
        LocalDate travelDate = LocalDate.parse(request.get("travelDate").toString());
        String groupName = request.get("groupName").toString();
        Long userId = ((Number) request.get("userId")).longValue();

        Map<String, Object> response =
                seatService.bookSeatGroup(tripId, travelDate, groupName, userId);

        return ResponseEntity.ok(response);

    } catch (Exception e) {
        return ResponseEntity.status(500).body(
                Map.of(
                        "success", false,
                        "message", "Error booking seat group: " + e.getMessage()
                )
        );
    }
}


    /* ---------------- CANCEL ---------------- */
  @DeleteMapping("/cancel")
public ResponseEntity<Map<String, Object>> cancelSeatsByBookingCode(
        @RequestBody Map<String, Object> request
) {

    if (!request.containsKey("bookingCode")) {
        return ResponseEntity.badRequest().body(
                Map.of("success", false, "message", "bookingCode is required")
        );
    }

    String bookingCode = request.get("bookingCode").toString();

    List<String> seatNumbers =
            request.containsKey("seatNumbers")
                    ? (List<String>) request.get("seatNumbers")
                    : null;

    return ResponseEntity.ok(
            seatService.cancelSeatsByBookingCode(
                    bookingCode,
                    seatNumbers
            )
    );
}


/*  --------------------- change seat -------------- */

@PostMapping("/change-seat")
public ResponseEntity<?> changeSeat(
        @RequestBody Map<String, Object> req
) {

    if (!req.containsKey("bookingCode")
            || !req.containsKey("oldSeatNumber")
            || !req.containsKey("newSeatNumber")
            || !req.containsKey("userId")) {

        return ResponseEntity.badRequest().body(
                Map.of("success", false, "message", "Missing required fields")
        );
    }

    return ResponseEntity.ok(
            seatService.changeSeat(
                    req.get("bookingCode").toString(),
                    req.get("oldSeatNumber").toString(),
                    req.get("newSeatNumber").toString(),
                    ((Number) req.get("userId")).longValue()
            )
    );
}


    /* ---------------- ADMIN RELEASE ---------------- */

 @PreAuthorize("hasAuthority('ROLE_OWNER')")
     @DeleteMapping("/admin/release")
    public ResponseEntity<Map<String, Object>> releaseSeatAdmin(@RequestBody Map<String, Object> request) {
        try {
            if (request == null || !request.containsKey("seatId")) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Missing required field: seatId"));
            }
            Long seatId = ((Number) request.get("seatId")).longValue();
            return ResponseEntity.ok(seatService.releaseSeat(seatId));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error releasing seat: " + e.getMessage()));
        }
    }

    /* ---------------- CHECK AVAILABILITY ---------------- */
   @GetMapping("/check-availability")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @RequestParam Long tripId,
            @RequestParam LocalDate travelDate,
            @RequestParam String seatNumber
    ) {
        try {
            if (tripId == null || travelDate == null ||
                seatNumber == null || seatNumber.isBlank()) {

                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message",
                                "Missing required parameters: tripId, travelDate, seatNumber")
                );
            }

            boolean available =
                    seatService.isSeatAvailable(tripId, travelDate, seatNumber);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "tripId", tripId,
                    "travelDate", travelDate,
                    "seatNumber", seatNumber,
                    "available", available
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(
                    Map.of("success", false, "message", e.getMessage())
            );
        }
    }


    /* ---------------- NEARBY GENDER CHECK ---------------- */
     @GetMapping("/nearby-gender")
    public ResponseEntity<List<Map<String, String>>> getNearbySeatsGender(
            @RequestParam Long tripId,
            @RequestParam LocalDate travelDate,
            @RequestParam String seatNumber
    ) {
        return ResponseEntity.ok(
                seatService.getNearbySeatsGender(tripId, travelDate, seatNumber)
        );
    }
    /* ---------------- BEST AVAILABLE SUGGESTION ---------------- */
@GetMapping("/suggest-best")
    public ResponseEntity<Map<String, Object>> suggestBestAvailableSeats(
            @RequestParam Long tripId,
            @RequestParam LocalDate travelDate,
            @RequestParam int count
    ) {
        return ResponseEntity.ok(
                seatService.suggestBestAvailableSeats(tripId, travelDate, count)
        );
    }

    /* ---------------- SUGGEST BASED ON USER HISTORY ---------------- */
    @GetMapping("/suggest-history")
    public ResponseEntity<Map<String, Object>> suggestSeatsBasedOnHistory(@RequestParam Long userId,
                                                                          @RequestParam int count) {
        return ResponseEntity.ok(seatService.suggestSeatsBasedOnHistory(userId, count));
    }

    /* ---------------- GROUP SEAT SEARCH ---------------- */ @GetMapping("/group-search")
    public ResponseEntity<Map<String, Object>> getGroupSeats(
            @RequestParam Long tripId,
            @RequestParam LocalDate travelDate,
            @RequestParam int passengerCount
    ) {
        return ResponseEntity.ok(
                seatService.getGroupSeats(tripId, travelDate, passengerCount)
        );
    }

    /* ---------------- GROUP CHANGE ---------------- */
 @PostMapping("/change-group")
    public ResponseEntity<Map<String, Object>> changeGroupSeats(
            @RequestBody Map<String, Object> request
    ) {
        try {
            if (request == null ||
                !request.containsKey("bookingCode") ||
                !request.containsKey("newGroupId") ||
                !request.containsKey("travelDate")) {

                return ResponseEntity.badRequest().body(
                        Map.of("success", false,
                                "message", "Missing bookingCode, newGroupId, travelDate")
                );
            }

            String bookingCode = request.get("bookingCode").toString();
            String newGroupId = request.get("newGroupId").toString();
            LocalDate travelDate =
                    LocalDate.parse(request.get("travelDate").toString());

            return ResponseEntity.ok(
                    seatService.changeGroupSeats(
                            bookingCode,
                            newGroupId,
                            travelDate
                    )
            );
        } catch (Exception e) {
            return ResponseEntity.status(500).body(
                    Map.of("success", false, "message", e.getMessage())
            );
        }
    }

    /* ---------------- BEST GROUP SUGGESTION ---------------- */
     @GetMapping("/suggest-best-group")
    public ResponseEntity<Map<String, Object>> suggestBestGroup(
            @RequestParam Long tripId,
            @RequestParam LocalDate travelDate,
            @RequestParam int passengerCount
    ) {
        if (tripId == null || travelDate == null || passengerCount <= 0) {
            return ResponseEntity.badRequest().body(
                    Map.of("success", false, "message", "Invalid parameters")
            );
        }

        return ResponseEntity.ok(
                seatService.suggestBestGroup(tripId, travelDate, passengerCount)
        );
    }

    /* ---------------- SEAT AVAILABILITY SUMMARY ---------------- */
    @GetMapping("/summary/{tripId}")
    public ResponseEntity<Map<String, Object>> getSeatAvailabilitySummary(@PathVariable Long tripId) {
        try {
            if (tripId == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid tripId"));
            }
            List<TripSeatResponseDTO> allSeats = seatService.getSeatsByTrip(tripId);
            long available = allSeats.stream().filter(s -> "AVAILABLE".equals(s.getStatus())).count();
            long held = allSeats.stream().filter(s -> "HELD".equals(s.getStatus())).count();
            long booked = allSeats.stream().filter(s -> "BOOKED".equals(s.getStatus())).count();
            
            return ResponseEntity.ok(Map.of(
                    "tripId", tripId,
                    "totalSeats", allSeats.size(),
                    "available", available,
                    "held", held,
                    "booked", booked,
                    "success", true
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error fetching summary: " + e.getMessage()));
        }
    }
}
