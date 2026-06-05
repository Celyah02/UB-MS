package com.utility.billing.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Registration response after OTP is sent")
public record RegisterResponse(
		@Schema(example = "Registration successful. Please verify the OTP sent to your email.")
		String message,

		@Schema(example = "jean.uwimana@example.com")
		String email) {
}
