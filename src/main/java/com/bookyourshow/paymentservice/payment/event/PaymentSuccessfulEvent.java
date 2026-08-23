package com.bookyourshow.paymentservice.payment.event;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentSuccessfulEvent(
        Long paymentId,
        Long bookingId,
        Long userId,
        BigDecimal amount,
        String transactionId,
        Instant occurredAt
) {
}