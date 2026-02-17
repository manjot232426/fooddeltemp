package com.paymentservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.paymentservice.model.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findAllByOrderId(Long orderId);  // For user's payment history for an order
    List<Payment> findAllByUserId(Long userId);    // (Optional) For user's all payment attempts
    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);
}