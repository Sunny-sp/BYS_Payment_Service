package com.bookyourshow.paymentservice.payment.producer;

import com.bookyourshow.paymentservice.payment.event.PaymentSuccessfulEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventProducer {

    private static final String TOPIC = "payment-successful";

    private final KafkaTemplate<String, PaymentSuccessfulEvent> kafkaTemplate;

    public PaymentEventProducer(
            KafkaTemplate<String, PaymentSuccessfulEvent> kafkaTemplate
    ) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPaymentSuccessful(
            PaymentSuccessfulEvent event
    ) {
        kafkaTemplate.send(
                TOPIC,
                event.bookingId().toString(),
                event
        );
    }
}