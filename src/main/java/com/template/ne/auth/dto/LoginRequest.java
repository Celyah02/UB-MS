package com.template.ne.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Login request using email and password")
public record LoginRequest(
		@Schema(example = "jordan.river@example.com")
		@NotBlank(message = "Email is required") @Email(message = "Please provide a valid email address") String email,
		@Schema(example = "User123!")
		@NotBlank(message = "Password is required") String password) {
}
