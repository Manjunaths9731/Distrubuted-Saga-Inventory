package com.example.inventory_service.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendInventoryReserved(String orderId) {
        String payload = "{\"orderId\":\"" + orderId + "\"}";
        kafkaTemplate.send("InventoryReservedTopic", payload);
    }

    public void sendInventoryReservationFailed(String orderId) {
        String payload = "{\"orderId\":\"" + orderId + "\"}";
        kafkaTemplate.send("InventoryReservationFailedTopic", payload);
    }

    public void sendCompensationCompleted(String orderId) {
        String payload = "{\"orderId\":\"" + orderId + "\"}";
        kafkaTemplate.send("InventoryCompensationCompletedTopic", payload);
    }
}
