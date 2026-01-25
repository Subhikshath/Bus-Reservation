// package mini.projectt.BusReservation.service.userService;

// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.stereotype.Service;
// import org.springframework.web.client.RestTemplate;

// @Service
// public class SmsService {

//     @Value("${fast2sms.api.key}")
//     private String apiKey;

//     private final RestTemplate restTemplate = new RestTemplate();

//     public void sendOtp(String phone, String otp) {

//         String url =
//                 "https://www.fast2sms.com/dev/bulkV2" +
//                 "?authorization=" + apiKey +
//                 "&route=otp" +
//                 "&variables_values=" + otp +
//                 "&numbers=" + phone;

//         restTemplate.getForObject(url, String.class);
//     }
// }
