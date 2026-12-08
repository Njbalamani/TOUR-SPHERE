package com.toursphere.booking;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Default payment gateway. It intentionally does not fabricate a successful capture:
 * paid reservations are recorded as PENDING_OFFLINE until an operator confirms manual
 * settlement, or a real provider implementation is configured. Free reservations
 * require no payment.
 */
@Component
public class OfflinePaymentGateway implements PaymentGateway {

    @Override
    public String providerName() {
        return "offline";
    }

    @Override
    public PaymentResult process(PaymentRequest request) {
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return new PaymentResult(providerName(), PaymentStatus.NOT_REQUIRED, null,
                    "No payment required for this reservation.");
        }
        return new PaymentResult(providerName(), PaymentStatus.PENDING_OFFLINE, null,
                "Online payment is not configured. Reservation awaits manual settlement and operator confirmation.");
    }
}
