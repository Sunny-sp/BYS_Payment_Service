package com.bookyourshow.paymentservice.config;

import com.bookyourshow.paymentservice.payment.event.PaymentSuccessfulEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    // =========================
    // PRODUCER
    // =========================

    @Bean
    public ProducerFactory<String, PaymentSuccessfulEvent>
    paymentProducerFactory(
            @Value("${spring.kafka.bootstrap-servers}")
            String bootstrapServers
    ) {

        Map<String, Object> config = new HashMap<>();

        config.put(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers
        );

        config.put(
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class
        );

        config.put(
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                JsonSerializer.class
        );

        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, PaymentSuccessfulEvent>
    paymentKafkaTemplate(
            ProducerFactory<String, PaymentSuccessfulEvent>
                    paymentProducerFactory
    ) {

        return new KafkaTemplate<>(paymentProducerFactory);
    }


    // =========================
    // CONSUMER
    // =========================

    @Bean
    public ConsumerFactory<String, PaymentSuccessfulEvent>
    paymentConsumerFactory(
            @Value("${spring.kafka.bootstrap-servers}")
            String bootstrapServers
    ) {

        Map<String, Object> config = new HashMap<>();

        config.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers
        );

        config.put(
                ConsumerConfig.GROUP_ID_CONFIG,
                "payment-service-test"
        );

        config.put(
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class
        );

        config.put(
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                JsonDeserializer.class
        );

        JsonDeserializer<PaymentSuccessfulEvent> deserializer =
                new JsonDeserializer<>(PaymentSuccessfulEvent.class);

        deserializer.addTrustedPackages(
                "com.bookyourshow.paymentservice.payment.event"
        );

        return new DefaultKafkaConsumerFactory<>(
                config,
                new StringDeserializer(),
                deserializer
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PaymentSuccessfulEvent>
    paymentKafkaListenerContainerFactory(
            ConsumerFactory<String, PaymentSuccessfulEvent>
                    paymentConsumerFactory
    ) {

        ConcurrentKafkaListenerContainerFactory<String, PaymentSuccessfulEvent>
                factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(paymentConsumerFactory);

        return factory;
    }
}