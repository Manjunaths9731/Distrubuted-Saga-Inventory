package com.example.payment_service.service;

import com.example.payment_service.dto.PaymentRequestEvent;
import com.example.payment_service.kafka.PaymentEventProducer;
import com.example.payment_service.model.Payment;
import com.example.payment_service.model.PaymentStatus;
import com.example.payment_service.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer producer;

    @Transactional
    public void processPayment(PaymentRequestEvent event) {
        Payment payment = new Payment();
        payment.setOrderId(event.getOrderId());
        payment.setCustomerId(event.getCustomerId());
        payment.setAmount(event.getAmount());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        // Mock payment processing
        boolean success = mockPaymentProcessing();

        if (success) {
            payment.setStatus(PaymentStatus.AUTHORIZED);
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            producer.sendPaymentAuthorized(event.getOrderId().toString());
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            producer.sendPaymentFailed(event.getOrderId().toString());
        }
    }

    private boolean mockPaymentProcessing() {
        // 80% chance of success
        return new Random().nextInt(10) < 8;
    }
}
