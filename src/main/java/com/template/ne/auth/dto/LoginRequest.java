package com.template.ne.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Login request using email and password")
public record LoginRequest(
		@Schema(example = "admin@example.com")
		@NotBlank @Email String email,
		@Schema(example = "Admin123!")
		@NotBlank String password) {
}
