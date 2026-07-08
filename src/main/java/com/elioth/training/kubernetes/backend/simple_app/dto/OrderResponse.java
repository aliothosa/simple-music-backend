package com.elioth.training.kubernetes.backend.simple_app.dto;

import com.elioth.training.kubernetes.backend.simple_app.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
		Long id,
		Long customerId,
		String customerName,
		OrderStatus status,
		Instant placedAt,
		BigDecimal total,
		List<OrderLineResponse> items) {

	public record OrderLineResponse(
			Long productId,
			String sku,
			String productName,
			int quantity,
			BigDecimal unitPrice,
			BigDecimal lineTotal) {
	}
}
