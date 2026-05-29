package com.template.ne.user;

import java.util.List;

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

	private final AppUserService userService;

	public UserController(AppUserService userService) {
		this.userService = userService;
	}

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

	@GetMapping("/admin")
	@Operation(
			summary = "List all users",
			description = "Admin endpoint. Returns all registered users in the system.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public List<UserResponse> findAllUsers() {
		return userService.findAllUsers();
	}
}
