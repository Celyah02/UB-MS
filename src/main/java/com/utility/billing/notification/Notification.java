package com.utility.billing.notification;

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

/**
 * JPA entity for in-app notifications.
 * Every notification is also emailed to the recipient when applicable.
 */
@Entity
@Table(name = "notifications")
public class Notification {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column
	private Long userId;

	@Column(nullable = false)
	private String recipientEmail;

	@Column(nullable = false)
	private String recipientName;

	@Column(nullable = false)
	private String subject;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String message;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private NotificationType notificationType;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private NotificationStatus status;

	@Column(nullable = false)
	private boolean emailSent;

	@Column(nullable = false)
	private Instant createdAt;

	protected Notification() {
	}

	public Notification(
			Long userId,
			String recipientEmail,
			String recipientName,
			String subject,
			String message,
			NotificationType notificationType) {
		this.userId = userId;
		this.recipientEmail = recipientEmail;
		this.recipientName = recipientName;
		this.subject = subject;
		this.message = message;
		this.notificationType = notificationType;
		this.status = NotificationStatus.UNREAD;
		this.emailSent = false;
	}

	@PrePersist
	void onCreate() {
		this.createdAt = Instant.now();
	}

	public void markEmailSent() {
		this.emailSent = true;
	}

	public Long getId() {
		return id;
	}

	public Long getUserId() {
		return userId;
	}

	public String getRecipientEmail() {
		return recipientEmail;
	}

	public String getRecipientName() {
		return recipientName;
	}

	public String getSubject() {
		return subject;
	}

	public String getMessage() {
		return message;
	}

	public NotificationType getNotificationType() {
		return notificationType;
	}

	public NotificationStatus getStatus() {
		return status;
	}

	public boolean isEmailSent() {
		return emailSent;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
