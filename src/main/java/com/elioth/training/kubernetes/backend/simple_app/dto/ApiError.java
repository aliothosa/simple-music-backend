package com.elioth.training.kubernetes.backend.simple_app.dto;

import java.time.Instant;
import java.util.Map;

public record ApiError(
		Instant timestamp,
		int status,
		String error,
		String message,
		String path,
		Map<String, String> validationErrors) {
}
