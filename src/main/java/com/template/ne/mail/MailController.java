package com.template.ne.mail;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.template.ne.mail.dto.TestEmailResponse;
import com.template.ne.user.AppUser;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/emails")
@Tag(name = "Emails", description = "SMTP email testing endpoints")
@SecurityRequirement(name = "bearerAuth")
public class MailController {

	private final MailService mailService;

	public MailController(MailService mailService) {
		this.mailService = mailService;
	}

	@PostMapping("/test")
	@Operation(
			summary = "Send random test email",
			description = "Sends a random test code to the currently authenticated user's email address.")
	public TestEmailResponse sendTestEmail(@AuthenticationPrincipal AppUser currentUser) {
		mailService.sendRandomTestEmail(currentUser);
		return new TestEmailResponse("A test email has been sent successfully", currentUser.getEmail());
	}

	@PostMapping("/admin/users/{userId}/test")
	@Operation(
			summary = "Send random test email to selected user",
			description = "Admin endpoint. Sends a structured random test-code email to the selected user.")
	public TestEmailResponse sendTestEmailToUser(@PathVariable Long userId) {
		AppUser recipient = mailService.sendRandomTestEmailToUser(userId);
		return new TestEmailResponse("A test email has been sent successfully", recipient.getEmail());
	}
}
