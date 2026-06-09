package com.payment.reconciliation_service.service;


import com.payment.reconciliation_service.dto.ReconciliationRequest;
import com.payment.reconciliation_service.entity.Reconciliation;
import com.payment.reconciliation_service.repo.ReconciliationRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReconciliationService {

    private final ReconciliationRepo reconciliationRepo;

    // Manual reconciliation triggered via API
    public Reconciliation reconcile(ReconciliationRequest request) {

        Reconciliation record = new Reconciliation();
        record.setPaymentId(request.getPaymentId());
        record.setExpectedStatus(request.getExpectedStatus());
        record.setActualStatus(request.getActualStatus());

        // Compare expected vs actual
        if (request.getExpectedStatus()
                .equalsIgnoreCase(request.getActualStatus())) {
            record.setReconcileStatus("MATCHED");
            record.setRemarks("Payment status matches bank ledger");
            log.info("Payment {} reconciled — MATCHED", request.getPaymentId());
        } else {
            record.setReconcileStatus("MISMATCHED");
            record.setRemarks("Expected: " + request.getExpectedStatus()
                    + " but bank shows: " + request.getActualStatus());
            log.warn("Payment {} reconciled — MISMATCHED", request.getPaymentId());
        }

        return reconciliationRepo.save(record);
    }

    // Get all mismatched payments
    public List<Reconciliation> getMismatches() {
        return reconciliationRepo.findByReconcileStatus("MISMATCHED");
    }

    // Scheduled job — runs every 1 minute automatically
    @Scheduled(fixedDelay = 60000)
    public void scheduledReconciliation() {
        log.info("Running scheduled reconciliation check...");

        // In real world — fetch PENDING payments from payment-service
        // and compare with bank ledger API
        // For now we just log it
        List<Reconciliation> mismatches = getMismatches();

        if (mismatches.isEmpty()) {
            log.info("Scheduled reconciliation complete — no mismatches found");
        } else {
            log.warn("Scheduled reconciliation found {} mismatches!", 
                    mismatches.size());
            mismatches.forEach(m ->
                log.warn("Mismatch — paymentId: {} | Expected: {} | Actual: {}",
                        m.getPaymentId(),
                        m.getExpectedStatus(),
                        m.getActualStatus())
            );
        }
    }
}
