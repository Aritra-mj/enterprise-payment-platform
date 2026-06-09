package com.payment.fraud_service.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.payment.fraud_service.dto.FraudRequest;
import com.payment.fraud_service.entity.FraudResult;
import com.payment.fraud_service.repo.FraudRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudService {
   private final FraudRepository fraudRepository;

   private static final double MAX_AMOUNT = 50000.0; // Example threshold
   private static final int MAX_TXN_PER_HOUR = 5;

    public FraudResult checkFraud(FraudRequest request) {

        FraudResult result = new FraudResult();
        result.setPaymentId(request.getPaymentId());
        result.setSenderId(request.getSenderId());
        result.setAmount(request.getAmount());

        // Rule 1: amount exceeds max limit
        if (request.getAmount() > MAX_AMOUNT) {
            result.setStatus("FRAUDULENT");
            result.setReason("Amount exceeds fraud threshold of 50000");
            log.warn("Fraud detected for paymentId: {} - high amount", 
                    request.getPaymentId());
            return fraudRepository.save(result);
        }
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        long recentTxnCount = fraudRepository
                .countBySenderIdAndCheckedAtAfter(
                    request.getSenderId(), 
                    oneHourAgo
                );

        if (recentTxnCount >= MAX_TXN_PER_HOUR) {
            result.setStatus("FRAUDULENT");
            result.setReason("Too many transactions in last 1 hour: " 
                    + recentTxnCount);
            log.warn("Fraud detected for paymentId: {} - too many txns", 
                    request.getPaymentId());
            return fraudRepository.save(result);
        }
      
        if (request.getAmount() >= 10000 && 
                request.getAmount() % 1000 == 0) {
            log.info("Suspicious round amount flagged for paymentId: {}", 
                    request.getPaymentId());
            // we flag but don't block — just mark as warning in reason
            result.setStatus("SAFE");
            result.setReason("Warning: large round amount detected but allowed");
            return fraudRepository.save(result);
        }

        // All checks passed
        result.setStatus("SAFE");
        result.setReason("No fraud detected");
        log.info("Payment cleared fraud check: {}", request.getPaymentId());
        return fraudRepository.save(result);
    }

}
