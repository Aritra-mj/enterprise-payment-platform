package com.payment.payment_service.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.MediaType;

import com.payment.payment_service.dto.ValidationRequest;
import com.payment.payment_service.dto.ValidationResponse;
import com.payment.payment_service.dto.FraudRequest;
import com.payment.payment_service.dto.FraudResponse;
import com.payment.payment_service.entity.Payment;
import com.payment.payment_service.repository.PaymentRepo;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

import lombok.extern.slf4j.Slf4j;
@Service
@Slf4j
public class PaymentService {
    private final PaymentRepo paymentRepo;
    private final RedisTemplate<String, String> redisTemplate;
    private final WebClient validationWebClient;
    private final WebClient fraudWebClient;

    private static final String IDEMPOTENCY_PREFIX = "payment:idempotency:";
    private static final long TTL_HOURS = 24;
    private final ExecutorService exc= Executors.newFixedThreadPool(10);

    public PaymentService(
            PaymentRepo paymentRepo,
            RedisTemplate<String, String> redisTemplate,
            @Qualifier("validationWebClient") WebClient validationWebClient,
            @Qualifier("fraudWebClient") WebClient fraudWebClient) {
        this.paymentRepo = paymentRepo;
        this.redisTemplate = redisTemplate;
        this.validationWebClient = validationWebClient;
        this.fraudWebClient = fraudWebClient;
    }

    public Payment initiatePayment(Payment payment) {

        
        String paymentId = UUID.randomUUID().toString();
        payment.setPaymentId(paymentId);

        CountDownLatch latch = new CountDownLatch(2);
        AtomicReference<ValidationResponse> validationResponseRef = new AtomicReference<>();
        AtomicReference<FraudResponse> fraudResponseRef = new AtomicReference<>();
       
        String redisKey = IDEMPOTENCY_PREFIX + paymentId;
        String existingStatus = redisTemplate.opsForValue().get(redisKey);

        if (existingStatus != null) {
            log.info("Duplicate request detected for paymentId: {}", paymentId);
            return paymentRepo.findByPaymentId(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));
        }
         log.info("Calling validation service for paymentId: {}", paymentId);
         exc.submit(()->{
            try{
                ValidationResponse response = validationWebClient.post()
         .uri("/api/validation/validate")
         .contentType(MediaType.APPLICATION_JSON)
         .bodyValue(new ValidationRequest(paymentId,payment.getSenderId(),
          payment.getReceiverId(), payment.getAmount()))
          .retrieve()
          .bodyToMono(ValidationResponse.class)
          .block();
          validationResponseRef.set(response);

            }catch(Exception e){
                log.error("Error calling validation service for paymentId: {}", paymentId, e);
            }finally{
             
                  latch.countDown();
            }
         });


          log.info("Calling Fraud service for paymentId: {}", paymentId);
           exc.submit(()-> {
            try{
                 FraudResponse fraudResponse =fraudWebClient.post()
         .uri("/api/fraud/check")
         .contentType(MediaType.APPLICATION_JSON)
         .bodyValue(new FraudRequest(paymentId,payment.getSenderId(),
          payment.getReceiverId(), payment.getAmount()))
          .retrieve()
          .bodyToMono(FraudResponse.class)
          .block();
          fraudResponseRef.set(fraudResponse);
} catch(Exception e){
                log.error("Error calling fraud service for paymentId: {}", paymentId, e);
            }finally{
             
                  latch.countDown();
            }
    });
            try {
            boolean completed = latch.await(10, TimeUnit.SECONDS);
            if (!completed) {
                log.error("Timeout waiting for validation/fraud check");
                payment.setStatus("FAILED");
                return paymentRepo.save(payment);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            payment.setStatus("FAILED");
            return paymentRepo.save(payment);
        }
            ValidationResponse validationResponse = validationResponseRef.get();
           if(validationResponse == null || validationResponse.getStatus().equals("INVALID")) {
             payment.setStatus("FAILED");
             payment.setPaymentId(paymentId);
             payment.setMassage(validationResponse.getMessage());
             Payment failed = paymentRepo.save(payment);

            log.warn("Payment validation failed for paymentId: {}", paymentId,validationResponse != null ? validationResponse.getMessage() : "No response");
            
          }
              FraudResponse fraudResponse = fraudResponseRef.get();
        if(fraudResponse == null || fraudResponse.getStatus().equals("FRAUDULENT")) {
             payment.setStatus("FAILED");
             payment.setPaymentId(paymentId);
             payment.setMassage(fraudResponse.getMessage());
            log.warn("Payment validation failed for paymentId: {}", paymentId,fraudResponse != null ? fraudResponse.getMessage() : "No response");
            return paymentRepo.save(payment);
          }

         payment.setStatus("SUCCESS");       
        Payment savedPayment = paymentRepo.save(payment);
        log.info("Payment saved with id: {}", savedPayment.getPaymentId());

        
        redisTemplate.opsForValue().set(
            redisKey,
            "SUCCESS",
            TTL_HOURS,
            TimeUnit.HOURS
        );

        return savedPayment;
    }

    public Payment getPayment(String paymentId) {
        return paymentRepo.findByPaymentId(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
    }
    
}
