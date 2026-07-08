package com.elioth.training.kubernetes.backend.simple_app.service;

import com.elioth.training.kubernetes.backend.simple_app.domain.Customer;
import com.elioth.training.kubernetes.backend.simple_app.domain.InventoryItem;
import com.elioth.training.kubernetes.backend.simple_app.domain.Product;
import com.elioth.training.kubernetes.backend.simple_app.domain.StoreOrder;
import com.elioth.training.kubernetes.backend.simple_app.dto.CreateOrderRequest;
import com.elioth.training.kubernetes.backend.simple_app.dto.OrderResponse;
import com.elioth.training.kubernetes.backend.simple_app.exception.BusinessRuleException;
import com.elioth.training.kubernetes.backend.simple_app.exception.ResourceNotFoundException;
import com.elioth.training.kubernetes.backend.simple_app.mapper.OrderMapper;
import com.elioth.training.kubernetes.backend.simple_app.repository.CustomerRepository;
import com.elioth.training.kubernetes.backend.simple_app.repository.InventoryItemRepository;
import com.elioth.training.kubernetes.backend.simple_app.repository.OrderRepository;
import com.elioth.training.kubernetes.backend.simple_app.repository.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

	private final OrderRepository orderRepository;
	private final CustomerRepository customerRepository;
	private final ProductRepository productRepository;
	private final InventoryItemRepository inventoryItemRepository;
	private final OrderMapper orderMapper;

	@Transactional
	public OrderResponse placeOrder(CreateOrderRequest request) {
		Customer customer = customerRepository.findById(request.customerId())
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));
		StoreOrder order = StoreOrder.builder()
				.customer(customer)
				.build();

		for (CreateOrderRequest.OrderLineRequest line : request.items()) {
			Product product = productRepository.findById(line.productId())
					.orElseThrow(() -> new ResourceNotFoundException("Product not found: " + line.productId()));
			if (!product.isActive()) {
				throw new BusinessRuleException("Product is inactive: " + product.getSku());
			}
			InventoryItem inventory = inventoryItemRepository.findByProductId(product.getId())
					.orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + product.getId()));
			if (inventory.getQuantityOnHand() < line.quantity()) {
				throw new BusinessRuleException("Insufficient stock for product: " + product.getSku());
			}
			inventory.adjustQuantity(-line.quantity());
			order.addItem(product, line.quantity());
		}

		return orderMapper.toResponse(orderRepository.save(order));
	}

	@Transactional(readOnly = true)
	public OrderResponse getById(Long id) {
		return orderMapper.toResponse(orderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id)));
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> getByCustomer(Long customerId) {
		if (!customerRepository.existsById(customerId)) {
			throw new ResourceNotFoundException("Customer not found: " + customerId);
		}
		return orderRepository.findByCustomerIdOrderByPlacedAtDesc(customerId).stream()
				.map(orderMapper::toResponse)
				.toList();
	}
}
