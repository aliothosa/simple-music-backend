package com.elioth.training.kubernetes.backend.simple_app.controller;

import com.elioth.training.kubernetes.backend.simple_app.dto.CreateOrderRequest;
import com.elioth.training.kubernetes.backend.simple_app.dto.OrderResponse;
import com.elioth.training.kubernetes.backend.simple_app.service.OrderService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@PostMapping
	public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody CreateOrderRequest request) {
		OrderResponse order = orderService.placeOrder(request);
		return ResponseEntity.created(URI.create("/api/orders/" + order.id())).body(order);
	}

	@GetMapping("/{id}")
	public OrderResponse getById(@PathVariable Long id) {
		return orderService.getById(id);
	}

	@GetMapping
	public List<OrderResponse> getByCustomer(@RequestParam Long customerId) {
		return orderService.getByCustomer(customerId);
	}
}
