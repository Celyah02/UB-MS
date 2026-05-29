package com.template.ne.admin;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin", description = "Admin-only endpoints")
public class AdminController {

	@GetMapping("/dashboard")
	@Operation(
			summary = "Admin dashboard check",
			description = "Sample protected endpoint that requires the ADMIN role.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public Map<String, String> dashboard() {
		return Map.of("message", "Admin access granted");
	}
}
