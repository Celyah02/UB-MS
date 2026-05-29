package com.template.ne.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Registration request for a normal user account")
public record RegisterRequest(
		@Schema(example = "Jane")
		@NotBlank String firstName,
		@Schema(example = "Doe")
		@NotBlank String lastName,
		@Schema(example = "jane.doe@example.com")
		@NotBlank @Email String email,
		@Schema(example = "Password123!")
		@NotBlank @Size(min = 8, message = "Password must contain at least 8 characters") String password) {
}
