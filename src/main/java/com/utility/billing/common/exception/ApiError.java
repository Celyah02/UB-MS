package com.utility.billing.common.exception;

import java.time.Instant;
import java.util.List;

/** Standard JSON error body returned by the GlobalExceptionHandler. */
public record ApiError(
		Instant timestamp,
		int status,
		String error,
		List<String> messages,
		String path) {

	public static ApiError of(int status, String error, List<String> messages, String path) {
		return new ApiError(Instant.now(), status, error, messages, path);
	}
}
