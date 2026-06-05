package com.utility.billing.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Login request")
public record LoginRequest(
		@Schema(example = "jean.uwimana@example.com")
		@NotBlank(message = "Email is required")
		@Email(message = "Please provide a valid email address")
		String email,

		@Schema(example = "User123!")
		@NotBlank(message = "Password is required")
		String password) {
}
