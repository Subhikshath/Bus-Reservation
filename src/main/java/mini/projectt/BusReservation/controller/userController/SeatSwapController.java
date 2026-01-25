package mini.projectt.BusReservation.controller.userController;

import mini.projectt.BusReservation.dto.seat.SeatSwapRequestDTO;
import mini.projectt.BusReservation.service.seat.SeatSwapService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/seat-swap")
public class SeatSwapController {

    private final SeatSwapService service;

    public SeatSwapController(SeatSwapService service) {
        this.service = service;
    }

   @PostMapping("/request")
    public ResponseEntity<?> requestSwap(
            @RequestBody SeatSwapRequestDTO dto
    ) {
        return ResponseEntity.ok(
                service.requestSwap(
                        dto.getRequesterBookingCode(),
                        dto.getRequesterSeatNumber(),
                        dto.getTargetBookingCode(),
                        dto.getTargetSeatNumber(),
                        dto.getReason()
                )
        );
    }

    @PostMapping("/accept")
    public ResponseEntity<?> acceptSwap(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(
                service.acceptSwap(
                        ((Number) req.get("swapId")).longValue(),
                        ((Number) req.get("userId")).longValue()
                )
        );
    }

    @PostMapping("/reject")
    public ResponseEntity<?> rejectSwap(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(
                service.rejectSwap(
                        ((Number) req.get("swapId")).longValue(),
                        ((Number) req.get("userId")).longValue()
                )
        );
    }

    @PostMapping("/cancel")
    public ResponseEntity<?> cancelSwap(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(
                service.cancelSwap(
                        ((Number) req.get("swapId")).longValue(),
                        ((Number) req.get("userId")).longValue()
                )
        );
    }

    @GetMapping("/incoming/{userId}")
    public ResponseEntity<?> incoming(@PathVariable Long userId) {
        return ResponseEntity.ok(service.incoming(userId));
    }

    @GetMapping("/outgoing/{userId}")
    public ResponseEntity<?> outgoing(@PathVariable Long userId) {
        return ResponseEntity.ok(service.outgoing(userId));
    }
}
