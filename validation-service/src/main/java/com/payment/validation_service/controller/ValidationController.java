package com.payment.validation_service.controller;
import com.payment.validation_service.dto.ValidationRequest;
import com.payment.validation_service.entity.ValidationResult;
import com.payment.validation_service.service.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/validation")
@RequiredArgsConstructor
@Slf4j
public class ValidationController {
    private final ValidationService validationService;

    @PostMapping("/validate")
    public ResponseEntity<ValidationResult> validate(
            @RequestBody ValidationRequest request) {

        log.info("Validation request received for paymentId: {}",
                request.getPaymentId());

        ValidationResult result = validationService.validate(
                request.getPaymentId(),
                request.getSenderId(),
                request.getReceiverId(),
                request.getAmount()
        );

        return ResponseEntity.ok(result);
    }

}
