package com.payment.payment_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.payment.payment_service.entity.Payment;

public interface PaymentRepo extends JpaRepository<Payment, Long>{
    Optional<Payment> findByPaymentId(String paymentId);
    boolean existsByPaymentId(String paymentId);

}
