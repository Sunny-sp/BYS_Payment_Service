package com.bookyourshow.paymentservice.common.response;

public record ApiResponse<T>(
        String message,
        T data
){}
