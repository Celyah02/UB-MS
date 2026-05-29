package com.template.ne.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.template.ne.auth.dto.AuthResponse;
import com.template.ne.auth.dto.LoginRequest;
import com.template.ne.auth.dto.RegisterRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Registration and login endpoints")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(
			summary = "Register normal user",
			description = "Creates a normal USER account and returns a JWT token.",
			responses = {
					@ApiResponse(responseCode = "201", description = "User registered"),
					@ApiResponse(responseCode = "400", description = "Validation error or email already registered")
			})
	public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
		return authService.register(request);
	}

	@PostMapping("/login")
	@Operation(
			summary = "Login",
			description = "Authenticates an existing user or seeded admin and returns a JWT token.",
			responses = {
					@ApiResponse(responseCode = "200", description = "Login successful"),
					@ApiResponse(responseCode = "401", description = "Invalid email or password")
			})
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}
}
