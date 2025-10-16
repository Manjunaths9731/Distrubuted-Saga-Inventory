package com.example.orchestrator_service.repository;


import com.example.orchestrator_service.model.Saga;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SagaRepository extends JpaRepository<Saga, UUID> {

    Optional<Saga> findByOrderId(UUID orderId);
}
