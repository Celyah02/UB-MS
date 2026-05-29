package com.template.ne.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Simple API message response")
public record ApiMessageResponse(
		@Schema(example = "Item has been successfully deleted")
		String message) {
}
