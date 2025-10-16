package com.example.orchestrator_service.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SagaEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendCancelInventoryCommand(String orderId) {
        String payload = "{\"orderId\":\"" + orderId + "\"}";
        kafkaTemplate.send("InventoryReservationCanceledTopic", payload);
    }
}
