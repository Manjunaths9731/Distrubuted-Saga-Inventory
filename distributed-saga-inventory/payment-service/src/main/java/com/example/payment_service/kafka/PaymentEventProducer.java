package com.example.payment_service.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendPaymentAuthorized(String orderId) {
        String payload = "{\"orderId\":\"" + orderId + "\"}";
        kafkaTemplate.send("PaymentAuthorizedTopic", payload);
    }

    public void sendPaymentFailed(String orderId) {
        String payload = "{\"orderId\":\"" + orderId + "\"}";
        kafkaTemplate.send("PaymentFailedTopic", payload);
    }
}
