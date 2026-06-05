package com.utility.billing.audit;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/** Stores audit trail entries for security-sensitive user actions. */
@Entity
@Table(name = "audit_logs")
public class AuditLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AuditAction action;

	@Column
	private Long userId;

	@Column(nullable = false)
	private String email;

	@Column(nullable = false)
	private String details;

	@Column(nullable = false)
	private Instant performedAt;

	protected AuditLog() {
	}

	public AuditLog(AuditAction action, Long userId, String email, String details) {
		this.action = action;
		this.userId = userId;
		this.email = email;
		this.details = details;
	}

	@PrePersist
	void onCreate() {
		this.performedAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public AuditAction getAction() {
		return action;
	}

	public Long getUserId() {
		return userId;
	}

	public String getEmail() {
		return email;
	}

	public String getDetails() {
		return details;
	}

	public Instant getPerformedAt() {
		return performedAt;
	}
}
