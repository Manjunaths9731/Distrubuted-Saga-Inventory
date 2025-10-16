package com.example.inventory_service.service;

import com.example.inventory_service.dto.InventoryRequestEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryEventConsumer {

    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "InventoryReservationRequestedTopic", groupId = "inventory_group")
    public void handleInventoryRequest(String message) {
        try {
            InventoryRequestEvent event = objectMapper.readValue(message, InventoryRequestEvent.class);
            inventoryService.reserveStock(event);
        } catch (Exception e) {
            e.printStackTrace();
            // Optional: send failure event
        }
    }

    @KafkaListener(topics = "InventoryReservationCanceledTopic", groupId = "inventory_group")
    public void handleCancelInventory(String message) {
        try {
            InventoryRequestEvent event = objectMapper.readValue(message, InventoryRequestEvent.class);
            inventoryService.releaseStock(event);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
