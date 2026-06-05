package com.utility.billing.auth.dto;

import com.utility.billing.common.validation.ValidationPatterns;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Request body for OTP verification after registration. */
public record VerifyOtpRequest(
		@Schema(example = "jean.uwimana@example.com")
		@NotBlank(message = "Email is required")
		@Email(message = "Please provide a valid email address")
		String email,

		@Schema(example = "482913")
		@NotBlank(message = "OTP is required")
		@Pattern(regexp = ValidationPatterns.OTP_CODE, message = "OTP must be a 6-digit code")
		String otp) {
}
