package com.payment.validation_service.service;

import com.payment.validation_service.entity.ValidationResult;
import com.payment.validation_service.repo.ValidationRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ValidationService {

    private final ValidationRepo validationRepo;

    public ValidationResult validate(String paymentId, String senderId,
                                     String receiverId, Double amount) {

        ValidationResult result = new ValidationResult();
        result.setPaymentId(paymentId);

        // Rule 1: amount must be greater than 0
        if (amount == null || amount <= 0) {
            result.setStatus("INVALID");
            result.setReason("Amount must be greater than 0");
            log.warn("Validation failed for paymentId: {} - invalid amount", paymentId);
            return validationRepo.save(result);
        }

        // Rule 2: amount must not exceed 100000
        if (amount > 100000) {
            result.setStatus("INVALID");
            result.setReason("Amount exceeds maximum limit of 100000");
            log.warn("Validation failed for paymentId: {} - amount exceeds limit", paymentId);
            return validationRepo.save(result);
        }

        // Rule 3: senderId must not be null or empty
        if (senderId == null || senderId.trim().isEmpty()) {
            result.setStatus("INVALID");
            result.setReason("Sender ID is missing");
            log.warn("Validation failed for paymentId: {} - missing senderId", paymentId);
            return validationRepo.save(result);
        }

        // Rule 4: receiverId must not be null or empty
        if (receiverId == null || receiverId.trim().isEmpty()) {
            result.setStatus("INVALID");
            result.setReason("Receiver ID is missing");
            log.warn("Validation failed for paymentId: {} - missing receiverId", paymentId);
            return validationRepo.save(result);
        }

        // Rule 5: sender and receiver must be different
        if (senderId.equals(receiverId)) {
            result.setStatus("INVALID");
            result.setReason("Sender and Receiver cannot be the same");
            log.warn("Validation failed for paymentId: {} - same sender and receiver", paymentId);
            return validationRepo.save(result);
        }

        // All rules passed
        result.setStatus("VALID");
        result.setReason("All validations passed");
        log.info("Validation passed for paymentId: {}", paymentId);
        return validationRepo.save(result);
    }
}