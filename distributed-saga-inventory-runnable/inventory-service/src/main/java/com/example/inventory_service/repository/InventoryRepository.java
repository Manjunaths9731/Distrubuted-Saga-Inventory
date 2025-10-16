package com.example.inventory_service.repository;

import com.example.inventory_service.model.Inventory;
import com.example.inventory_service.model.InventoryStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Inventory> findByItemIdAndStatus(String itemId, InventoryStatus status);
}
