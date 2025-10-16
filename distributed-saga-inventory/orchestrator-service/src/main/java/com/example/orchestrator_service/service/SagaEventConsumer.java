package com.example.orchestrator_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SagaEventConsumer {

    private final SagaOrchestratorService sagaService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "PaymentFailedTopic", groupId = "orchestrator_group")
    public void handlePaymentFailed(String message) {
        try {
            UUID orderId = objectMapper.readTree(message).get("orderId").asText() != null
                    ? UUID.fromString(objectMapper.readTree(message).get("orderId").asText())
                    : null;
            sagaService.handlePaymentFailed(orderId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @KafkaListener(topics = "PaymentAuthorizedTopic", groupId = "orchestrator_group")
    public void handlePaymentSucceeded(String message) {
        try {
            UUID orderId = UUID.fromString(objectMapper.readTree(message).get("orderId").asText());
            sagaService.handlePaymentSucceeded(orderId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @KafkaListener(topics = "InventoryCompensationCompletedTopic", groupId = "orchestrator_group")
    public void handleCompensationCompleted(String message) {
        try {
            UUID orderId = UUID.fromString(objectMapper.readTree(message).get("orderId").asText());
            sagaService.handleCompensationCompleted(orderId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
