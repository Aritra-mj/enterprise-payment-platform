package com.payment.fraud_service.dto;
import lombok.Data;

@Data
public class FraudRequest {
    private String paymentId;
    private String senderId;
    private String receiverId;
    private Double amount;

}
