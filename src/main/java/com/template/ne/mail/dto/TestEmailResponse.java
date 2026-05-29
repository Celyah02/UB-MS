package com.template.ne.mail.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response after sending a test email")
public record TestEmailResponse(
		@Schema(example = "A test email has been sent successfully")
		String message,

		@Schema(example = "admin@example.com")
		String sentTo) {
}
