package com.elioth.training.kubernetes.backend.simple_app.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CreateOrderRequest(
		@NotNull Long customerId,
		@NotEmpty List<@Valid OrderLineRequest> items) {

	public record OrderLineRequest(
			@NotNull Long productId,
			@Min(1) int quantity) {
	}
}
