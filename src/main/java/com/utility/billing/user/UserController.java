package com.utility.billing.user;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.utility.billing.auth.dto.AuthResponse.UserResponse;
import com.utility.billing.user.dto.UpdateUserStatusRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** REST endpoints for viewing and managing user accounts. */
@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User management endpoints")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/me")
	@Operation(
			summary = "Get current user",
			description = "Returns the profile for the authenticated user.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public UserResponse me(@AuthenticationPrincipal User user) {
		return userService.toResponse(user);
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(
			summary = "List all users",
			description = "Admin only. Returns all registered users.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public List<UserResponse> findAllUsers() {
		return userService.findAllUsers();
	}

	@PatchMapping("/{id}/status")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(
			summary = "Update user status",
			description = "Admin only. Activates or deactivates a user account.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public UserResponse updateStatus(
			@PathVariable Long id,
			@Valid @RequestBody UpdateUserStatusRequest request) {
		return userService.updateStatus(id, request);
	}
}
