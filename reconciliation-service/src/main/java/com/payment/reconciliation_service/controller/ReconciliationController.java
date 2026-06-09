package com.payment.reconciliation_service.controller;


import com.payment.reconciliation_service.dto.ReconciliationRequest;
import com.payment.reconciliation_service.entity.Reconciliation;
import com.payment.reconciliation_service.service.ReconciliationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reconciliation")
@RequiredArgsConstructor
@Slf4j
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    @PostMapping("/reconcile")
    public ResponseEntity<Reconciliation> reconcile(
            @RequestBody ReconciliationRequest request) {
        log.info("Reconciliation request for paymentId: {}", 
                request.getPaymentId());
        Reconciliation record = 
                reconciliationService.reconcile(request);
        return ResponseEntity.ok(record);
    }

    @GetMapping("/mismatches")
    public ResponseEntity<List<Reconciliation>> getMismatches() {
        return ResponseEntity.ok(reconciliationService.getMismatches());
    }
}
