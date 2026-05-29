package com.template.ne.user;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.template.ne.auth.dto.AuthResponse.UserResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "Authenticated user endpoints")
public class UserController {

	@GetMapping("/me")
	@Operation(
			summary = "Get current user",
			description = "Returns the profile for the user attached to the Bearer token.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public UserResponse me(@AuthenticationPrincipal AppUser user) {
		return new UserResponse(
				user.getId(),
				user.getFirstName(),
				user.getLastName(),
				user.getEmail(),
				user.getRole());
	}
}
