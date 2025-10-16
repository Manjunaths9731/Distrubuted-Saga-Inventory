package com.example.payment_service.service;

import com.example.payment_service.dto.PaymentRequestEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "InventoryReservedTopic", groupId = "payment_group")
    public void handleInventoryReserved(String message) {
        try {
            PaymentRequestEvent event = objectMapper.readValue(message, PaymentRequestEvent.class);
            paymentService.processPayment(event);
        } catch (Exception e) {
            e.printStackTrace();
            // Optional: send payment failed event if parsing fails
        }
    }
}
