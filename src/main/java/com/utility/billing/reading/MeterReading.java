package com.utility.billing.reading;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.utility.billing.meter.Meter;
import com.utility.billing.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Records a monthly meter reading captured by an operator.
 * Unique constraint on (meter, billingMonth, billingYear) ensures
 * only one reading is captured per meter per calendar month.
 */
@Entity
@Table(
		name = "meter_readings",
		uniqueConstraints = @UniqueConstraint(
				name = "uq_meter_reading_month_year",
				columnNames = { "meter_id", "billing_month", "billing_year" }))
public class MeterReading {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "meter_id", nullable = false)
	private Meter meter;

	/** Previous reading value at the start of the billing period. */
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal previousReading;

	/** Current reading value captured by the operator. Must exceed previousReading. */
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal currentReading;

	/** Actual date the reading was taken in the field. */
	@Column(nullable = false)
	private LocalDate readingDate;

	/** Billing month (1–12) derived from readingDate. */
	@Column(nullable = false)
	private int billingMonth;

	/** Billing year derived from readingDate. */
	@Column(nullable = false)
	private int billingYear;

	/** Units consumed in this period: currentReading - previousReading. */
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal unitsConsumed;

	/** The operator user who captured this reading. */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "captured_by", nullable = false)
	private User capturedBy;

	@Column(nullable = false)
	private Instant createdAt;

	protected MeterReading() {
	}

	public MeterReading(
			Meter meter,
			BigDecimal previousReading,
			BigDecimal currentReading,
			LocalDate readingDate,
			User capturedBy) {
		this.meter = meter;
		this.previousReading = previousReading;
		this.currentReading = currentReading;
		this.readingDate = readingDate;
		this.billingMonth = readingDate.getMonthValue();
		this.billingYear = readingDate.getYear();
		this.unitsConsumed = currentReading.subtract(previousReading);
		this.capturedBy = capturedBy;
	}

	@PrePersist
	void onCreate() {
		this.createdAt = Instant.now();
	}

	public Long getId() { return id; }
	public Meter getMeter() { return meter; }
	public BigDecimal getPreviousReading() { return previousReading; }
	public BigDecimal getCurrentReading() { return currentReading; }
	public LocalDate getReadingDate() { return readingDate; }
	public int getBillingMonth() { return billingMonth; }
	public int getBillingYear() { return billingYear; }
	public BigDecimal getUnitsConsumed() { return unitsConsumed; }
	public User getCapturedBy() { return capturedBy; }
	public Instant getCreatedAt() { return createdAt; }
}
