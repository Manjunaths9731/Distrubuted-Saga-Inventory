package com.example.orchestrator_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "saga")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Saga {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID orderId;

    @Enumerated(EnumType.STRING)
    private SagaStatus status;

    private String lastEvent; // Optional: last event name

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
