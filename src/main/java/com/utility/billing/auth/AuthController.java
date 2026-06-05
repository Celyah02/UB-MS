package com.utility.billing.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.utility.billing.auth.dto.AuthResponse;
import com.utility.billing.auth.dto.LoginRequest;
import com.utility.billing.auth.dto.RegisterRequest;
import com.utility.billing.auth.dto.RegisterResponse;
import com.utility.billing.auth.dto.VerifyOtpRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Public auth endpoints: register, verify-otp, and login. */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Registration, OTP verification, and login")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(
			summary = "Register a new user",
			description = "Creates an inactive user account and sends a 6-digit OTP by email.",
			responses = {
					@ApiResponse(responseCode = "201", description = "User registered and OTP sent"),
					@ApiResponse(responseCode = "400", description = "Validation error or duplicate email/phone")
			})
	public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
		return authService.register(request);
	}

	@PostMapping("/verify-otp")
	@Operation(
			summary = "Verify OTP",
			description = "Verifies the OTP sent by email and activates the account. Returns a JWT token.",
			responses = {
					@ApiResponse(responseCode = "200", description = "OTP verified and account activated"),
					@ApiResponse(responseCode = "400", description = "Invalid or expired OTP")
			})
	public AuthResponse verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
		return authService.verifyOtp(request);
	}

	@PostMapping("/login")
	@Operation(
			summary = "Login",
			description = "Authenticates an active user and returns a JWT token.",
			responses = {
					@ApiResponse(responseCode = "200", description = "Login successful"),
					@ApiResponse(responseCode = "401", description = "Invalid email or password"),
					@ApiResponse(responseCode = "403", description = "Account not activated")
			})
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}
}
