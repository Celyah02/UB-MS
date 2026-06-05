package com.utility.billing.health;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Simple health check endpoint for monitoring service availability. */
@RestController
@RequestMapping("/api/health")
@Tag(name = "Health", description = "Service health check")
public class HealthController {

	@GetMapping
	@Operation(summary = "Health check", description = "Returns service status")
	public Map<String, String> health() {
		return Map.of("status", "UP", "service", "utility-billing-system");
	}
}
