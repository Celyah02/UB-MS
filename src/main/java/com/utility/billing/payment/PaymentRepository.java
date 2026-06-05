package com.utility.billing.payment;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for Payment entity lookups and persistence. */
public interface PaymentRepository extends JpaRepository<Payment, Long> {

	/** Retrieves all payments for a specific bill, newest first. */
	List<Payment> findByBillIdOrderByCreatedAtDesc(Long billId);

	/** Retrieves all payments recorded by a specific user. */
	List<Payment> findByRecordedByIdOrderByCreatedAtDesc(Long userId);
}
