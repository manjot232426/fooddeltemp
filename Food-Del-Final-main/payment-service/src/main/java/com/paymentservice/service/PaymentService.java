package com.paymentservice.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.paymentservice.dto.CreatePaymentRequest;
import com.paymentservice.dto.PaymentEvent;
import com.paymentservice.kafka.PaymentEventProducer;
import com.paymentservice.model.Payment;
import com.paymentservice.model.PaymentOption;
import com.paymentservice.model.PaymentStatus;
import com.paymentservice.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;
    private final PaymentOptionService paymentOptionService;

    public PaymentService(PaymentRepository paymentRepository,
                         PaymentEventProducer paymentEventProducer,
                         PaymentOptionService paymentOptionService) {
        this.paymentRepository = paymentRepository;
        this.paymentEventProducer = paymentEventProducer;
        this.paymentOptionService = paymentOptionService;
    }

    // Create a new payment attempt using DTO
    public Payment createPayment(CreatePaymentRequest request) {
        // Validate and find payment option by name
        PaymentOption paymentOption = paymentOptionService.getPaymentOptionByName(request.getPaymentMethod());
        if (paymentOption == null) {
            throw new RuntimeException("Invalid payment method: " + request.getPaymentMethod());
        }
        // Create Payment entity
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setUserId(request.getUserId());
        payment.setPaymentOptionId(paymentOption.getId());
        payment.setAmount(request.getAmount());
        payment.setStatus(PaymentStatus.SUCCESS); // Or use your own logic if needed
        payment.setTransactionReference(request.getTransactionReference());
        payment.setRazorpayOrderId(request.getRazorpayOrderId());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        // Publish payment event to Kafka
        PaymentEvent event = new PaymentEvent(
            savedPayment.getId(),
            savedPayment.getOrderId(),
            savedPayment.getUserId(),
            savedPayment.getAmount(),
            savedPayment.getStatus(),
            "PAYMENT_COMPLETED",
            savedPayment.getRazorpayOrderId(),
            savedPayment.getTransactionReference()
        );
        paymentEventProducer.sendPaymentEvent(event);

        return savedPayment;
    }

    // Get payment by its paymentId
    public Optional<Payment> getPaymentById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Payment id must not be null");
        }
        return paymentRepository.findById(id);
    }

    // Get all payment attempts for an order
    public List<Payment> getPaymentsByOrderId(Long orderId) {
        return paymentRepository.findAllByOrderId(orderId);
    }

    // Get all payment attempts for a user
    public List<Payment> getPaymentsByUserId(Long userId) {
        return paymentRepository.findAllByUserId(userId);
    }

    // Get all payments (for admin)
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Update payment status (called by system, not user!)
    public Payment updatePaymentStatus(Long paymentId, PaymentStatus status, String transactionReference) {
        if (paymentId == null) {
            throw new IllegalArgumentException("Payment id must not be null");
        }
        Optional<Payment> optionalPayment = paymentRepository.findById(paymentId);
        if (optionalPayment.isPresent()) {
            Payment payment = optionalPayment.get();
            payment.setStatus(status);
            payment.setTransactionReference(transactionReference);
            payment.setUpdatedAt(LocalDateTime.now());
            Payment updatedPayment = paymentRepository.save(payment);

            // Publish payment status update event
            String eventType = status == PaymentStatus.SUCCESS ? "PAYMENT_COMPLETED" : "PAYMENT_FAILED";
            PaymentEvent event = new PaymentEvent(
                updatedPayment.getId(),
                updatedPayment.getOrderId(),
                updatedPayment.getUserId(),
                updatedPayment.getAmount(),
                updatedPayment.getStatus(),
                eventType,
                updatedPayment.getRazorpayOrderId(),
                updatedPayment.getTransactionReference()
            );
            paymentEventProducer.sendPaymentEvent(event);

            return updatedPayment;
        }
        throw new RuntimeException("Payment not found with id: " + paymentId);
    }

    // Update status by Razorpay orderId (webhook scenario)
    public void updatePaymentStatusByRazorpayOrderId(String razorpayOrderId, PaymentStatus status, String razorpayPaymentId) {
        Optional<Payment> optional = paymentRepository.findByRazorpayOrderId(razorpayOrderId);
        if (optional.isPresent()) {
            Payment payment = optional.get();
            payment.setStatus(status);
            payment.setTransactionReference(razorpayPaymentId);
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);

            // Publish payment status update event
            String eventType = status == PaymentStatus.SUCCESS ? "PAYMENT_COMPLETED" : "PAYMENT_FAILED";
            PaymentEvent event = new PaymentEvent(
                payment.getId(),
                payment.getOrderId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getStatus(),
                eventType,
                payment.getRazorpayOrderId(),
                payment.getTransactionReference()
            );
            paymentEventProducer.sendPaymentEvent(event);
        }
    }
}