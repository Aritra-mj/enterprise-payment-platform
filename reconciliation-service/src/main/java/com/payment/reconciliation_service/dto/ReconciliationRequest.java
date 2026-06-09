package com.payment.reconciliation_service.dto;
import lombok.Data;
@Data
public class ReconciliationRequest {
 private String paymentId;
    private String expectedStatus;
    private String actualStatus;
}
