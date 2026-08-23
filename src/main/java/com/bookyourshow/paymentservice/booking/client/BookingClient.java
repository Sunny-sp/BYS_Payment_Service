package com.bookyourshow.paymentservice.booking.client;

import com.bookyourshow.paymentservice.booking.dto.response.BookingResponse;
import com.bookyourshow.paymentservice.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "booking-service",
        url = "${booking-service.url}",
        configuration = FeignConfig.class
)
public interface BookingClient {

    @GetMapping("/bookings/internal/{bookingId}")
    BookingResponse getBookingById(
            @PathVariable("bookingId") Long bookingId
    );
}