package com.template.ne.item.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for admin item updates")
public record UpdateItemRequest(
		@Schema(example = "Updated template item")
		@NotBlank(message = "Title is required")
		@Size(max = 120, message = "Title cannot be longer than 120 characters")
		String title,

		@Schema(example = "Admins can update this reusable CRUD record.")
		@NotBlank(message = "Description is required")
		@Size(max = 1000, message = "Description cannot be longer than 1000 characters")
		String description) {
}
