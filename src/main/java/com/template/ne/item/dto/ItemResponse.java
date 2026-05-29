package com.template.ne.item.dto;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Template item response")
public record ItemResponse(
		@Schema(example = "1")
		Long id,

		@Schema(example = "First template item")
		String title,

		@Schema(example = "This is a simple reusable CRUD record for testing the API template.")
		String description,

		@Schema(example = "jane.doe@example.com")
		String createdByEmail,

		Instant createdAt,
		Instant updatedAt) {
}
