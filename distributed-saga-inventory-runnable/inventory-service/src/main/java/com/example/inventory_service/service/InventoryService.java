package com.example.inventory_service.service;

import com.example.inventory_service.dto.InventoryRequestEvent;
import com.example.inventory_service.kafka.InventoryEventProducer;
import com.example.inventory_service.model.Inventory;
import com.example.inventory_service.model.InventoryStatus;
import com.example.inventory_service.repository.InventoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryEventProducer producer;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public void reserveStock(InventoryRequestEvent event) {
        UUID orderId = event.getOrderId();
        String itemId = event.getItemId();
        Integer quantity = event.getQuantity();

        Optional<Inventory> optionalInventory = inventoryRepository.findByItemIdAndStatus(itemId, InventoryStatus.AVAILABLE);

        if (optionalInventory.isPresent() && optionalInventory.get().getQuantity() >= quantity) {
            Inventory inventory = optionalInventory.get();
            inventory.setQuantity(inventory.getQuantity() - quantity);
            inventory.setStatus(InventoryStatus.RESERVED);
            inventoryRepository.save(inventory);

            producer.sendInventoryReserved(orderId.toString());
        } else {
            producer.sendInventoryReservationFailed(orderId.toString());
        }
    }

    @Transactional
    public void releaseStock(InventoryRequestEvent event) {
        String itemId = event.getItemId();
        Integer quantity = event.getQuantity();
        UUID orderId = event.getOrderId();

        Optional<Inventory> optionalInventory = inventoryRepository.findByItemIdAndStatus(itemId, InventoryStatus.RESERVED);

        if (optionalInventory.isPresent()) {
            Inventory inventory = optionalInventory.get();
            inventory.setQuantity(inventory.getQuantity() + quantity);
            inventory.setStatus(InventoryStatus.AVAILABLE);
            inventoryRepository.save(inventory);

            producer.sendCompensationCompleted(orderId.toString());
        }
    }
}
