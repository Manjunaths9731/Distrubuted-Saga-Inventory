package com.example.order_service.service;

import com.example.order_service.model.Order;
import com.example.order_service.model.OrderStatus;
import com.example.order_service.model.Outbox;
import com.example.order_service.repository.OrderRepository;
import com.example.order_service.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OutboxRepository outboxPublisher;

    public Order createOrder(String customerId, BigDecimal amount) {
        Order order = new Order();
        order.setCustomerId(customerId);
        order.setAmount(amount);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        orderRepository.save(order);

        Outbox outbox = new Outbox();
        outbox.setAggregateId(order.getId());
        outbox.setAggregateType("ORDER");
        outbox.setEventType("InventoryReservationRequestedEvent");
        outbox.setPayload("{\"orderId\":\"" + order.getId() + "\", \"amount\":" + amount + "}");
        outboxPublisher.save(outbox);

        return order;
    }
}
