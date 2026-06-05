package com.utility.billing.meter;

import java.time.Instant;
import java.time.LocalDate;

import com.utility.billing.customer.Customer;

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
 * Represents a utility meter (water or electricity) assigned to a customer.
 * Only ACTIVE meters can have readings captured.
 */
@Entity
@Table(name = "meters")
public class Meter {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@Column(nullable = false, unique = true)
	private String meterNumber;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private MeterType meterType;

	@Column(nullable = false)
	private LocalDate installationDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private MeterStatus status;

	@Column(nullable = false)
	private Instant createdAt;

	protected Meter() {
	}

	public Meter(
			Customer customer,
			String meterNumber,
			MeterType meterType,
			LocalDate installationDate,
			MeterStatus status) {
		this.customer = customer;
		this.meterNumber = meterNumber;
		this.meterType = meterType;
		this.installationDate = installationDate;
		this.status = status;
	}

	@PrePersist
	void onCreate() {
		this.createdAt = Instant.now();
	}

	public Long getId() { return id; }
	public Customer getCustomer() { return customer; }
	public String getMeterNumber() { return meterNumber; }
	public MeterType getMeterType() { return meterType; }
	public LocalDate getInstallationDate() { return installationDate; }
	public MeterStatus getStatus() { return status; }
	public Instant getCreatedAt() { return createdAt; }

	public void setStatus(MeterStatus status) { this.status = status; }
	public void setMeterType(MeterType meterType) { this.meterType = meterType; }
	public void setInstallationDate(LocalDate installationDate) { this.installationDate = installationDate; }
}
