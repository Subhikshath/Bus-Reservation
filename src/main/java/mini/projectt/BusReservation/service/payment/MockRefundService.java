package mini.projectt.BusReservation.service.payment;

import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import mini.projectt.BusReservation.enums.RefundStatus;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.model.payment.Refund;
import mini.projectt.BusReservation.repository.RefundRepository;

@Service
public class MockRefundService {

    private final RefundRepository refundRepository;

    public MockRefundService(RefundRepository refundRepository) {
        this.refundRepository = refundRepository;
    }

    private String generateRefundTxnId() {
        return "RFD" +
                LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) +
                RandomStringUtils.randomAlphanumeric(8).toUpperCase();
    }

    public Refund processRefund(String bookingCode, Double amount) {

        Refund refund = new Refund();
        refund.setBookingCode(bookingCode);
        refund.setAmount(amount);
        refund.setStatus(RefundStatus.SUCCESS);
        refund.setRefundTransactionId(generateRefundTxnId());
        refund.setRefundedAt(LocalDateTime.now());

        return refundRepository.save(refund);
    }
}
