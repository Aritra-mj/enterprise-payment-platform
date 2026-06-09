package com.payment.payment_service.dto;

import lombok.*;

@Data
@AllArgsConstructor
public class FraudRequest {
    
    private String paymentId;
    private String senderId;
    private String receiverId;
    private double amount;
}
