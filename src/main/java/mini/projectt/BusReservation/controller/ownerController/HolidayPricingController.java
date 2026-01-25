package mini.projectt.BusReservation.controller.ownerController;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.pricing.HolidayPricingRequestDTO;
import mini.projectt.BusReservation.service.pricing.HolidayPricingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/owner/holiday-pricing")
@RequiredArgsConstructor
public class HolidayPricingController {

    private final HolidayPricingService service;

    @PostMapping
    public ResponseEntity<?> addHoliday(
            @RequestBody HolidayPricingRequestDTO dto,
            @RequestParam Long ownerId
    ) {
        return ResponseEntity.ok(service.addHoliday(dto, ownerId));
    }

    @GetMapping
    public ResponseEntity<?> myHolidays(@RequestParam Long ownerId) {
        return ResponseEntity.ok(service.getOwnerHolidays(ownerId));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<?> toggle(
            @PathVariable Long id,
            @RequestParam boolean active
    ) {
        service.toggleHoliday(id, active);
        return ResponseEntity.ok("Updated");
    }
}
