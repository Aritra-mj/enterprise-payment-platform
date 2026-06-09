package com.payment.fraud_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.payment.fraud_service.dto.FraudRequest;
import com.payment.fraud_service.entity.FraudResult;
import com.payment.fraud_service.service.FraudService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@RestController
@RequestMapping("/api/fraud")
@RequiredArgsConstructor
@Slf4j
public class FraudController {
private final FraudService fraudService;

    @PostMapping("/check")
    public ResponseEntity<FraudResult> checkFraud(
            @RequestBody FraudRequest request) {

        log.info("Fraud check request for paymentId: {}", 
                request.getPaymentId());
        FraudResult result = fraudService.checkFraud(request);
        return ResponseEntity.ok(result);
    }
}
