package com.elioth.training.kubernetes.backend.simple_app.mapper;

import com.elioth.training.kubernetes.backend.simple_app.domain.OrderItem;
import com.elioth.training.kubernetes.backend.simple_app.domain.StoreOrder;
import com.elioth.training.kubernetes.backend.simple_app.dto.OrderResponse;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

	public OrderResponse toResponse(StoreOrder order) {
		return new OrderResponse(
				order.getId(),
				order.getCustomer().getId(),
				order.getCustomer().getName(),
				order.getStatus(),
				order.getPlacedAt(),
				order.getTotal(),
				order.getItems().stream().map(this::toLineResponse).toList());
	}

	private OrderResponse.OrderLineResponse toLineResponse(OrderItem item) {
		return new OrderResponse.OrderLineResponse(
				item.getProduct().getId(),
				item.getProduct().getSku(),
				item.getProduct().getName(),
				item.getQuantity(),
				item.getUnitPrice(),
				item.getLineTotal());
	}
}
