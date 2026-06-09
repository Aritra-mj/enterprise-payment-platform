package com.payment.payment_service.dto;

import lombok.*;

@Data 
@AllArgsConstructor
public class ValidationResponse {

    private String paymentId;
    private String status;
    private String message;
    

}
