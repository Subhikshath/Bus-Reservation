package mini.projectt.BusReservation.controller.ownerController;

import mini.projectt.BusReservation.dto.adminDTO.DenyRequestDTO;
import mini.projectt.BusReservation.dto.ownerDTO.BusRequestDTO;
import mini.projectt.BusReservation.dto.ownerDTO.BusRequestResponseDTO;
import mini.projectt.BusReservation.service.ownerService.BusService;

import org.springframework.http.MediaType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

@RestController
@RequestMapping("/api/bus-requests")
public class BusApprovalController {

    @Autowired
    private BusService busService;

    /* =====================================================
       OWNER → REQUEST NEW BUS
       (ROLE_OWNER enforced in SecurityFilterChain)
       ===================================================== */
 @PreAuthorize("hasAuthority('ROLE_OWNER')")
@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<?> requestBus(
        @RequestPart("data") String data,
        @RequestPart("front") MultipartFile front,
        @RequestPart("back") MultipartFile back,
        @RequestPart("left") MultipartFile left,
        @RequestPart("right") MultipartFile right,
        @RequestPart("rc") MultipartFile rc,
        @RequestPart("insurance") MultipartFile insurance,
        Authentication auth
) throws Exception {

    String email = ((UserDetails) auth.getPrincipal()).getUsername();

    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule()); // ✅ FIX
    mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    BusRequestDTO dto = mapper.readValue(data, BusRequestDTO.class);

    busService.submitBusRequest(
            email, dto,
            front, back, left, right,
            rc, insurance
    );

    return ResponseEntity.ok("Bus request submitted");
}



    /* =====================================================
       ADMIN → VIEW ALL BUS REQUESTS
       (ROLE_ADMIN enforced in SecurityFilterChain)
       ===================================================== */

   
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping
    public ResponseEntity<List<BusRequestResponseDTO>> getAllRequests() {
        return ResponseEntity.ok(busService.getAllBusRequests());
    }
    /* =====================================================
       ADMIN → APPROVE BUS REQUEST
       (ROLE_ADMIN enforced in SecurityFilterChain)
       ===================================================== */
  // ✅ APPROVE BUS REQUEST
    @PostMapping("/{id}/approve")
    public ResponseEntity<String> approveBus(@PathVariable Long id) {

        busService.approveBus(id);
        return ResponseEntity.ok("✅ Bus approved and added successfully");
    }

    /* =====================================================
       ADMIN → DENY BUS REQUEST
       (ROLE_ADMIN enforced in SecurityFilterChain)
       ===================================================== */

   @PreAuthorize("hasAuthority('ROLE_ADMIN')")
@PostMapping("/{id}/deny")
public ResponseEntity<?> denyBus(
        @PathVariable Long id,
        @RequestBody DenyRequestDTO dto) {

    busService.denyBus(id, dto.reason());
    return ResponseEntity.ok("Bus request denied");
}

}
