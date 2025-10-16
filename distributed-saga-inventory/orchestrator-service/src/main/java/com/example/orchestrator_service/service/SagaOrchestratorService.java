package com.example.orchestrator_service.service;

import com.example.orchestrator_service.kafka.SagaEventProducer;
import com.example.orchestrator_service.model.Saga;
import com.example.orchestrator_service.model.SagaStatus;
import com.example.orchestrator_service.repository.SagaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SagaOrchestratorService {

    private final SagaRepository sagaRepository;
    private final SagaEventProducer sagaEventProducer;

    @Transactional
    public void handleOrderCreated(UUID orderId) {
        Saga saga = new Saga();
        saga.setOrderId(orderId);
        saga.setStatus(SagaStatus.PENDING);
        saga.setCreatedAt(LocalDateTime.now());
        saga.setUpdatedAt(LocalDateTime.now());
        sagaRepository.save(saga);
    }

    @Transactional
    public void handlePaymentFailed(UUID orderId) {
        sagaRepository.findByOrderId(orderId).ifPresent(saga -> {
            saga.setStatus(SagaStatus.FAILED);
            saga.setUpdatedAt(LocalDateTime.now());
            sagaRepository.save(saga);

            sagaEventProducer.sendCancelInventoryCommand(orderId.toString());
        });
    }

    @Transactional
    public void handlePaymentSucceeded(UUID orderId) {
        sagaRepository.findByOrderId(orderId).ifPresent(saga -> {
            saga.setStatus(SagaStatus.COMPLETED);
            saga.setUpdatedAt(LocalDateTime.now());
            sagaRepository.save(saga);
        });
    }

    @Transactional
    public void handleCompensationCompleted(UUID orderId) {
        sagaRepository.findByOrderId(orderId).ifPresent(saga -> {
            saga.setStatus(SagaStatus.ROLLED_BACK);
            saga.setUpdatedAt(LocalDateTime.now());
            sagaRepository.save(saga);
        });
    }
}
