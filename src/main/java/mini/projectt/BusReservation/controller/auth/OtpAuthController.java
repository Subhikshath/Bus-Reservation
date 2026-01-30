package mini.projectt.BusReservation.controller.auth;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import mini.projectt.BusReservation.service.userService.OtpService;

@RestController
@RequestMapping("/auth/phone")
public class OtpAuthController {

    private final OtpService otpService;

    public OtpAuthController(OtpService otpService) {
        this.otpService = otpService;
    }

    // ================= SEND OTP (PHONE LOGIN) =================
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> req) {

        String phone = req.get("phone");

        if (phone == null || phone.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Phone number is required"));
        }

        otpService.sendOtp(phone);

        return ResponseEntity.ok(
                Map.of("message", "OTP sent to phone")
        );
    }

    // ================= VERIFY OTP (PHONE LOGIN) =================
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> req) {

        String phone = req.get("phone");
        String otp = req.get("otp");

        if (phone == null || otp == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Phone and OTP are required"));
        }

        String token = otpService.verifyOtp(phone, otp);

        return ResponseEntity.ok(
                Map.of(
                        "message", "Login successful",
                        "token", token
                )
        );
    }
}
