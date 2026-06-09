package com.payment.payment_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.payment.payment_service.entity.Payment;
import com.payment.payment_service.service.PaymentService;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/initiate")
    @RateLimiter(name="paymentRateLimiter", fallbackMethod="rateLimitFallback")
    public ResponseEntity<Payment> initiatePayment(@RequestBody Payment payment) {
        log.info("Received payment request from: {}", payment.getSenderId());
        Payment savedPayment = paymentService.initiatePayment(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedPayment);
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<Payment> getPayment(@PathVariable String paymentId) {
        log.info("Fetching payment: {}", paymentId);
        Payment payment = paymentService.getPayment(paymentId);
        return ResponseEntity.ok(payment);
    }

    public ResponseEntity<Payment> rateLimitFallback(Payment payment,Throwable t){
        log.warn("Rate limit exceeded for payment request from: {}", payment.getSenderId());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
    }
}
