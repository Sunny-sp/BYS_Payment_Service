package com.bookyourshow.paymentservice.booking.dto.response;

import java.math.BigDecimal;

public record BookingResponse(

        Long id,

        Long userId,

        BigDecimal totalAmount

) {
}