package com.payment.fraud_service.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.payment.fraud_service.entity.FraudResult;

public interface FraudRepository extends JpaRepository<FraudResult, Long> {
    List<FraudResult> findBySenderId(String senderId);
    long countBySenderIdAndCheckedAtAfter(String senderId, 
                                          java.time.LocalDateTime after);

}
