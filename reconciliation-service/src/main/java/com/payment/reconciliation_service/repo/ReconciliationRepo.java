package com.payment.reconciliation_service.repo;
import com.payment.reconciliation_service.entity.Reconciliation;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface  ReconciliationRepo extends JpaRepository<Reconciliation, Long> {
     List<Reconciliation> findByReconcileStatus(String status);

    boolean existsByPaymentId(String paymentId);
}
