package mini.projectt.BusReservation.controller.userController;

import mini.projectt.BusReservation.dto.adminDTO.TripSeatResponseDTO;
import mini.projectt.BusReservation.model.trip.TripSeat;
import mini.projectt.BusReservation.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<Map<String, Object>> holdSeat(@RequestBody Map<String, Object> request) {
        try {
            if (request == null || !request.containsKey("tripId") || !request.containsKey("seatNumber") || !request.containsKey("userId")) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Missing required fields: tripId, seatNumber, userId"));
            }
            Long tripId = ((Number) request.get("tripId")).longValue();
            String seatNumber = request.get("seatNumber").toString();
            Long userId = ((Number) request.get("userId")).longValue();
            String gender = request.containsKey("gender") ? request.get("gender").toString() : "N";
            return ResponseEntity.ok(seatService.holdSeat(tripId, seatNumber, userId, gender));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error holding seat: " + e.getMessage()));
        }
    }

    @PostMapping("/hold-multiple")
    public ResponseEntity<Map<String, Object>> holdMultipleSeats(@RequestBody Map<String, Object> request) {
        try {
            if (request == null || !request.containsKey("tripId") || !request.containsKey("seatNumbers") || !request.containsKey("userId")) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Missing required fields: tripId, seatNumbers, userId"));
            }
            Long tripId = ((Number) request.get("tripId")).longValue();
            List<String> seatNumbers = (List<String>) request.get("seatNumbers");
            Long userId = ((Number) request.get("userId")).longValue();
            String gender = request.containsKey("gender") ? request.get("gender").toString() : "N";
            return ResponseEntity.ok(seatService.holdMultipleSeats(tripId, seatNumbers, userId, gender));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error holding multiple seats: " + e.getMessage()));
        }
    }

    @PostMapping("/hold-group")
    public ResponseEntity<Map<String, Object>> holdSeatGroup(@RequestBody Map<String, Object> request) {
        try {
            if (request == null || !request.containsKey("tripId") || !request.containsKey("groupName") || !request.containsKey("userId")) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Missing required fields: tripId, groupName, userId"));
            }
            Long tripId = ((Number) request.get("tripId")).longValue();
            String groupName = request.get("groupName").toString();
            Long userId = ((Number) request.get("userId")).longValue();
            int minutes = request.containsKey("minutes") ? ((Number) request.get("minutes")).intValue() : 5;
            return ResponseEntity.ok(seatService.holdSeatGroup(tripId, groupName, userId, minutes));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error holding seat group: " + e.getMessage()));
        }
    }

    /* ---------------- BOOK ---------------- */
    @PostMapping("/book")
    public ResponseEntity<Map<String, Object>> bookSeat(@RequestBody Map<String, Object> request) {
        try {
            if (request == null || !request.containsKey("tripId") || !request.containsKey("seatNumber") || !request.containsKey("userId")) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Missing required fields: tripId, seatNumber, userId"));
            }
            Long tripId = ((Number) request.get("tripId")).longValue();
            String seatNumber = request.get("seatNumber").toString();
            Long userId = ((Number) request.get("userId")).longValue();
            String gender = request.containsKey("gender") ? request.get("gender").toString() : "N";

            Map<String, Object> response = seatService.bookSeat(tripId, seatNumber, userId, gender);
            // Check if booking was successful
            if (response.containsKey("success") && Boolean.FALSE.equals(response.get("success"))) {
                return ResponseEntity.badRequest().body(response);
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error booking seat: " + e.getMessage()));
        }
    }

    @PostMapping("/book-multiple")
    public ResponseEntity<Map<String, Object>> bookMultipleSeats(@RequestBody Map<String, Object> request) {
        try {
            if (request == null || !request.containsKey("tripId") || !request.containsKey("seatNumbers") || !request.containsKey("userId")) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Missing required fields: tripId, seatNumbers, userId"));
            }
            Long tripId = ((Number) request.get("tripId")).longValue();
            List<String> seatNumbers = (List<String>) request.get("seatNumbers");
            Long userId = ((Number) request.get("userId")).longValue();
            return ResponseEntity.ok(seatService.bookMultipleSeats(tripId, seatNumbers, userId));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error booking multiple seats: " + e.getMessage()));
        }
    }

    @PostMapping("/book-group")
    public ResponseEntity<Map<String, Object>> bookSeatGroup(@RequestBody Map<String, Object> request) {
        try {
            if (request == null || !request.containsKey("tripId") || !request.containsKey("groupName") || !request.containsKey("userId")) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Missing required fields: tripId, groupName, userId"));
            }
            Long tripId = ((Number) request.get("tripId")).longValue();
            String groupName = request.get("groupName").toString();
            Long userId = ((Number) request.get("userId")).longValue();
            return ResponseEntity.ok(seatService.bookSeatGroup(tripId, groupName, userId));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error booking seat group: " + e.getMessage()));
        }
    }

    /* ---------------- CANCEL ---------------- */
  @DeleteMapping("/cancel")
public ResponseEntity<Map<String, Object>> cancelSeatsByBookingCode(
        @RequestBody Map<String, Object> request) {

    if (request == null || !request.containsKey("bookingCode")) {
        return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", "Missing bookingCode"));
    }

    String bookingCode = request.get("bookingCode").toString();

    List<String> seatNumbers = request.containsKey("seatNumbers")
            ? (List<String>) request.get("seatNumbers")
            : null;

    return ResponseEntity.ok(
            seatService.cancelSeatsByBookingCode(bookingCode, seatNumbers)
    );
}


    /* ---------------- ADMIN RELEASE ---------------- */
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
    public ResponseEntity<Map<String, Object>> checkAvailability(@RequestParam Long tripId,
                                                                 @RequestParam String seatNumber) {
        try {
            if (tripId == null || seatNumber == null || seatNumber.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Missing required parameters: tripId, seatNumber"));
            }
            boolean available = seatService.isSeatAvailable(tripId, seatNumber);
            return ResponseEntity.ok(Map.of(
                    "tripId", tripId,
                    "seatNumber", seatNumber,
                    "available", available,
                    "success", true
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error checking availability: " + e.getMessage()));
        }
    }

    /* ---------------- NEARBY GENDER CHECK ---------------- */
    @GetMapping("/nearby-gender")
    public ResponseEntity<List<Map<String, String>>> getNearbySeatsGender(@RequestParam Long tripId,
                                                                          @RequestParam String seatNumber) {
        return ResponseEntity.ok(seatService.getNearbySeatsGender(tripId, seatNumber));
    }

    /* ---------------- BEST AVAILABLE SUGGESTION ---------------- */
    @GetMapping("/suggest-best")
    public ResponseEntity<Map<String, Object>> suggestBestAvailableSeats(@RequestParam Long tripId,
                                                                         @RequestParam int count) {
        return ResponseEntity.ok(seatService.suggestBestAvailableSeats(tripId, count));
    }

    /* ---------------- SUGGEST BASED ON USER HISTORY ---------------- */
    @GetMapping("/suggest-history")
    public ResponseEntity<Map<String, Object>> suggestSeatsBasedOnHistory(@RequestParam Long userId,
                                                                          @RequestParam int count) {
        return ResponseEntity.ok(seatService.suggestSeatsBasedOnHistory(userId, count));
    }

    /* ---------------- GROUP SEAT SEARCH ---------------- */
    @GetMapping("/group-search")
    public ResponseEntity<Map<String, Object>> getGroupSeats(@RequestParam Long tripId,
                                                             @RequestParam int passengerCount) {
        return ResponseEntity.ok(seatService.getGroupSeats(tripId, passengerCount));
    }

    /* ---------------- GROUP CHANGE ---------------- */
    @PostMapping("/change-group")
    public ResponseEntity<Map<String, Object>> changeGroupSeats(@RequestBody Map<String, Object> request) {
        try {
            if (request == null || !request.containsKey("bookingCode") || !request.containsKey("newGroupId")) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Missing required fields: bookingCode, newGroupId"));
            }
            String bookingCode = request.get("bookingCode").toString();
            String newGroupId = request.get("newGroupId").toString();
            Map<String, Object> response = seatService.changeGroupSeats(bookingCode, newGroupId);
            
            // Check if operation was successful
            if (response.containsKey("success") && Boolean.FALSE.equals(response.get("success"))) {
                return ResponseEntity.badRequest().body(response);
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error changing group: " + e.getMessage()));
        }
    }

    /* ---------------- BEST GROUP SUGGESTION ---------------- */
    @GetMapping("/suggest-best-group")
    public ResponseEntity<Map<String, Object>> suggestBestGroup(@RequestParam Long tripId,
                                                                @RequestParam int passengerCount) {
        try {
            if (tripId == null || passengerCount <= 0) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid tripId or passengerCount"));
            }
            return ResponseEntity.ok(seatService.suggestBestGroup(tripId, passengerCount));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error suggesting group: " + e.getMessage()));
        }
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
