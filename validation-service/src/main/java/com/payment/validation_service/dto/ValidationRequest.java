package com.payment.validation_service.dto;
import lombok.Data;

@Data
public class ValidationRequest {

    private String paymentId;
    private String senderId;
    private String receiverId;
    private Double amount;
}

