package com.paymentservice.repository;

import com.paymentservice.model.PaymentOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentOptionRepository extends JpaRepository<PaymentOption, Long> {
    Optional<PaymentOption> findByName(String name);
}