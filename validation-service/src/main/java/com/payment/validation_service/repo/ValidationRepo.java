package com.payment.validation_service.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.payment.validation_service.entity.ValidationResult;

public interface ValidationRepo extends JpaRepository<ValidationResult, Long> {
     Optional<ValidationResult> findByPaymentId(String paymentId);
}
