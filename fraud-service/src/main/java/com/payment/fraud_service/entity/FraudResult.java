package com.payment.fraud_service.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Data;
@Entity
@Table(name = "fraud_results")
@Data
public class FraudResult {
     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String paymentId;
    private String senderId;
    private Double amount;
    private String status;       // SAFE, FRAUDULENT
    private String reason;
    private LocalDateTime checkedAt;

    @PrePersist
    protected void onCreate() {
        checkedAt = LocalDateTime.now();
    }
}
