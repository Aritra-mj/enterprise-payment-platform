package com.payment.payment_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
@Data
@AllArgsConstructor
public class ValidationRequest {
        
    private String paymentId;
    private String senderId;
    private String receiverId;
    private double amount;

}
