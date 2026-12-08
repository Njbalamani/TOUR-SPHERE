package com.toursphere.booking;

import java.math.BigDecimal;

/**
 * Payment provider abstraction. Implementations must never receive or persist raw
 * card data - only the reservation reference, amount and currency are passed.
 */
public interface PaymentGateway {

    String providerName();

    PaymentResult process(PaymentRequest request);

    record PaymentRequest(BigDecimal amount, String currency, String reference, String description) {
    }

    record PaymentResult(String provider, PaymentStatus status, String reference, String message) {
    }
}
