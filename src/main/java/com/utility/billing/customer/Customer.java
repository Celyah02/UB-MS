package com.utility.billing.customer;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.utility.billing.meter.Meter;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * Represents a utility customer managed by WASAC/REG.
 * A customer may own multiple meters (water or electricity).
 * Inactive customers cannot be billed.
 */
@Entity
@Table(name = "customers")
public class Customer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String fullNames;

	@Column(nullable = false, unique = true)
	private String nationalId;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false, unique = true)
	private String phoneNumber;

	@Column(nullable = false)
	private String address;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private CustomerStatus status;

	@Column(nullable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	/** Meters assigned to this customer. */
	@OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
	private List<Meter> meters = new ArrayList<>();

	protected Customer() {
	}

	public Customer(
			String fullNames,
			String nationalId,
			String email,
			String phoneNumber,
			String address,
			CustomerStatus status) {
		this.fullNames = fullNames;
		this.nationalId = nationalId;
		this.email = email.toLowerCase();
		this.phoneNumber = phoneNumber;
		this.address = address;
		this.status = status;
	}

	@PrePersist
	void onCreate() {
		Instant now = Instant.now();
		this.createdAt = now;
		this.updatedAt = now;
	}

	@PreUpdate
	void onUpdate() {
		this.updatedAt = Instant.now();
	}

	public Long getId() { return id; }
	public String getFullNames() { return fullNames; }
	public String getNationalId() { return nationalId; }
	public String getEmail() { return email; }
	public String getPhoneNumber() { return phoneNumber; }
	public String getAddress() { return address; }
	public CustomerStatus getStatus() { return status; }
	public List<Meter> getMeters() { return meters; }
	public Instant getCreatedAt() { return createdAt; }
	public Instant getUpdatedAt() { return updatedAt; }

	public void setFullNames(String fullNames) { this.fullNames = fullNames; }
	public void setEmail(String email) { this.email = email.toLowerCase(); }
	public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
	public void setAddress(String address) { this.address = address; }
	public void setStatus(CustomerStatus status) { this.status = status; }
}
