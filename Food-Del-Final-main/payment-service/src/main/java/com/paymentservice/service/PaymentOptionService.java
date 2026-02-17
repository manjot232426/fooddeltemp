package com.paymentservice.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.paymentservice.model.PaymentOption;
import com.paymentservice.repository.PaymentOptionRepository;

@Service
public class PaymentOptionService {
    private final PaymentOptionRepository paymentOptionRepository;

    public PaymentOptionService(PaymentOptionRepository paymentOptionRepository) {
        this.paymentOptionRepository = paymentOptionRepository;
    }

    // Fetch all payment options
    public List<PaymentOption> getAllPaymentOptions() {
        return paymentOptionRepository.findAll();
    }

    // Fetch payment option by ID
    public Optional<PaymentOption> getPaymentOptionById(Long id) {
        if (id == null) {
        throw new IllegalArgumentException("Payment option id must not be null");
      }
        return paymentOptionRepository.findById(id);
    }
    
    // Fetch payment option by name
    public PaymentOption getPaymentOptionByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment option name must not be null or empty");
        }
        return paymentOptionRepository.findByName(name)
            .orElseThrow(() -> new RuntimeException("Payment option not found: " + name));
    }
}