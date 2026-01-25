package mini.projectt.BusReservation.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import mini.projectt.BusReservation.service.userService.OtpService;

@RestController
@RequestMapping("/auth")
public class OtpAuthController {

    private final OtpService otpService;

    public OtpAuthController(OtpService otpService) {
        this.otpService = otpService;
    }

    // ================= SEND OTP =================

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(
            @RequestBody Map<String, String> req
    ) {
        otpService.sendOtp(req.get("phone"));
        return ResponseEntity.ok(
                Map.of("message", "OTP sent successfully")
        );
    }

    // ================= VERIFY OTP =================

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(
            @RequestBody Map<String, String> req
    ) {
        String token = otpService.verifyOtp(
                req.get("phone"),
                req.get("otp")
        );

        return ResponseEntity.ok(
                Map.of("token", token)
        );
    }
}
