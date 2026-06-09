package com.payment.reconciliation_service.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.Data;
@Entity
@Table(name = "reconciliation")
@Data
public class Reconciliation {
   @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String paymentId;
    private String expectedStatus;   // what our DB says
    private String actualStatus;     // what bank ledger says
    private String reconcileStatus;  // MATCHED, MISMATCHED
    private String remarks;
    private LocalDateTime reconciledAt;

    @PrePersist
    protected void onCreate() {
        reconciledAt = LocalDateTime.now();
    }
}
