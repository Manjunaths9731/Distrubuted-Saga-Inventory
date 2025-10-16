package com.example.order_service.service;

import com.example.order_service.model.Outbox;
import com.example.order_service.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OutboxPublisherService {

    private KafkaTemplate<String, String> kafkaTemplate;
    private OutboxRepository outboxRepository;

    @Async
    public void publish(Outbox outbox) {
        kafkaTemplate.send("InventoryReservationRequestedTopic", outbox.getPayload());
        outbox.setProcessed(true);
        outboxRepository.save(outbox);
    }
}
