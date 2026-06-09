package com.payment.payment_service.dto;

import lombok.Data;

@Data
public class FraudResponse {
  private String paymentId;
  private String status;
  private String message;

}
