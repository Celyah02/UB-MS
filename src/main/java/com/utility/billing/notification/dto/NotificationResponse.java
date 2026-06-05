package com.utility.billing.notification.dto;

import java.time.Instant;

import com.utility.billing.notification.Notification;
import com.utility.billing.notification.NotificationStatus;
import com.utility.billing.notification.NotificationType;

import io.swagger.v3.oas.annotations.media.Schema;

/** API response DTO for a stored notification. */
public record NotificationResponse(
		@Schema(example = "1") Long id,
		@Schema(example = "Verify Your Utility Billing Account") String subject,
		@Schema(example = "Your OTP is 482913") String message,
		@Schema(example = "ACCOUNT_OTP") NotificationType notificationType,
		@Schema(example = "UNREAD") NotificationStatus status,
		@Schema(example = "true") boolean emailSent,
		@Schema(example = "2026-06-05T10:00:00Z") Instant createdAt) {

	public static NotificationResponse from(Notification notification) {
		return new NotificationResponse(
				notification.getId(),
				notification.getSubject(),
				notification.getMessage(),
				notification.getNotificationType(),
				notification.getStatus(),
				notification.isEmailSent(),
				notification.getCreatedAt());
	}
}
