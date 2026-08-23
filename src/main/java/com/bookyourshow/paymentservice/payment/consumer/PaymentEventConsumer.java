package com.bookyourshow.paymentservice.payment.consumer;

import com.bookyourshow.paymentservice.payment.event.PaymentSuccessfulEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {

    @KafkaListener(
            topics = "payment-successful",
            groupId = "payment-service-test",
            containerFactory = "paymentKafkaListenerContainerFactory"
    )
    public void consumePaymentSuccessful(
            PaymentSuccessfulEvent event
    ) {

        System.out.println(
                "PaymentSuccessfulEvent received: " + event
        );
    }
}