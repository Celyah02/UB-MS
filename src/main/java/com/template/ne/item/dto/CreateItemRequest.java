package com.template.ne.item.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for creating a template item")
public record CreateItemRequest(
		@Schema(example = "First template item")
		@NotBlank(message = "Title is required")
		@Size(max = 120, message = "Title cannot be longer than 120 characters")
		String title,

		@Schema(example = "This is a simple reusable CRUD record for testing the API template.")
		@NotBlank(message = "Description is required")
		@Size(max = 1000, message = "Description cannot be longer than 1000 characters")
		String description) {
}
