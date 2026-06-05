package com.utility.billing.payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.utility.billing.bill.Bill;
import com.utility.billing.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Records a single payment transaction against a bill.
 * A bill may have multiple payments (partial payments supported).
 * Each payment reduces the bill's outstanding balance.
 */
@Entity
@Table(name = "payments")
public class Payment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "bill_id", nullable = false)
	private Bill bill;

	/** Amount paid in RWF in this transaction. Must be > 0 and ≤ outstanding balance. */
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal amountPaid;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private PaymentMethod paymentMethod;

	/** The date the payment was physically received or processed. */
	@Column(nullable = false)
	private LocalDate paymentDate;

	/** Finance officer or operator who recorded this payment. */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "recorded_by", nullable = false)
	private User recordedBy;

	@Column(nullable = false)
	private Instant createdAt;

	protected Payment() {
	}

	public Payment(Bill bill, BigDecimal amountPaid, PaymentMethod paymentMethod, LocalDate paymentDate, User recordedBy) {
		this.bill = bill;
		this.amountPaid = amountPaid;
		this.paymentMethod = paymentMethod;
		this.paymentDate = paymentDate;
		this.recordedBy = recordedBy;
	}

	@PrePersist
	void onCreate() {
		this.createdAt = Instant.now();
	}

	public Long getId() { return id; }
	public Bill getBill() { return bill; }
	public BigDecimal getAmountPaid() { return amountPaid; }
	public PaymentMethod getPaymentMethod() { return paymentMethod; }
	public LocalDate getPaymentDate() { return paymentDate; }
	public User getRecordedBy() { return recordedBy; }
	public Instant getCreatedAt() { return createdAt; }
}
