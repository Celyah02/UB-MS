package com.utility.billing.notification;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.utility.billing.notification.dto.NotificationResponse;
import com.utility.billing.user.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * REST endpoints for users to view their notification history.
 */
@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "In-app notification history")
public class NotificationController {

	private final NotificationService notificationService;

	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@GetMapping("/me")
	@PreAuthorize("isAuthenticated()")
	@Operation(
			summary = "Get my notifications",
			description = "Returns notifications for the authenticated user.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public List<NotificationResponse> myNotifications(@AuthenticationPrincipal User user) {
		return notificationService.findByUserId(user.getId())
				.stream()
				.map(NotificationResponse::from)
				.toList();
	}
}
