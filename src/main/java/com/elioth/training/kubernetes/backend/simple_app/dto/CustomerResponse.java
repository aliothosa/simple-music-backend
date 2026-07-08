package com.elioth.training.kubernetes.backend.simple_app.dto;

import java.time.Instant;

public record CustomerResponse(
		Long id,
		String name,
		String email,
		String phone,
		Instant createdAt) {
}
