package com.elioth.training.kubernetes.backend.simple_app.service;

import com.elioth.training.kubernetes.backend.simple_app.domain.InventoryItem;
import com.elioth.training.kubernetes.backend.simple_app.domain.Product;
import com.elioth.training.kubernetes.backend.simple_app.domain.ProductType;
import com.elioth.training.kubernetes.backend.simple_app.dto.ProductRequest;
import com.elioth.training.kubernetes.backend.simple_app.dto.ProductResponse;
import com.elioth.training.kubernetes.backend.simple_app.exception.DuplicateResourceException;
import com.elioth.training.kubernetes.backend.simple_app.exception.ResourceNotFoundException;
import com.elioth.training.kubernetes.backend.simple_app.mapper.ProductMapper;
import com.elioth.training.kubernetes.backend.simple_app.repository.InventoryItemRepository;
import com.elioth.training.kubernetes.backend.simple_app.repository.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ProductService {

	private static final String DEFAULT_LOCATION = "Main floor";

	private final ProductRepository productRepository;
	private final InventoryItemRepository inventoryItemRepository;
	private final ProductMapper productMapper;

	@Transactional(readOnly = true)
	public List<ProductResponse> search(String query, ProductType type, boolean activeOnly) {
		String normalizedQuery = StringUtils.hasText(query) ? query.trim() : null;
		return productRepository.search(normalizedQuery, type, activeOnly).stream()
				.map(product -> productMapper.toResponse(product, findInventory(product.getId())))
				.toList();
	}

	@Transactional(readOnly = true)
	public ProductResponse getById(Long id) {
		Product product = findProduct(id);
		return productMapper.toResponse(product, findInventory(id));
	}

	@Transactional
	public ProductResponse create(ProductRequest request) {
		if (productRepository.existsBySku(request.sku())) {
			throw new DuplicateResourceException("Product SKU already exists: " + request.sku());
		}
		Product product = productRepository.save(productMapper.toEntity(request));
		InventoryItem inventory = InventoryItem.builder()
				.product(product)
				.quantityOnHand(defaultInt(request.initialQuantity(), 0))
				.reorderThreshold(defaultInt(request.reorderThreshold(), 3))
				.location(StringUtils.hasText(request.location()) ? request.location() : DEFAULT_LOCATION)
				.build();
		inventory = inventoryItemRepository.save(inventory);
		return productMapper.toResponse(product, inventory);
	}

	@Transactional
	public ProductResponse update(Long id, ProductRequest request) {
		Product product = findProduct(id);
		productRepository.findBySku(request.sku())
				.filter(existing -> !existing.getId().equals(id))
				.ifPresent(existing -> {
					throw new DuplicateResourceException("Product SKU already exists: " + request.sku());
				});
		productMapper.apply(product, request);
		InventoryItem inventory = findInventory(id);
		if (request.reorderThreshold() != null) {
			inventory.setReorderThreshold(request.reorderThreshold());
		}
		if (StringUtils.hasText(request.location())) {
			inventory.setLocation(request.location());
		}
		return productMapper.toResponse(product, inventory);
	}

	@Transactional
	public ProductResponse adjustInventory(Long productId, int quantityChange) {
		Product product = findProduct(productId);
		InventoryItem inventory = findInventory(productId);
		inventory.adjustQuantity(quantityChange);
		return productMapper.toResponse(product, inventory);
	}

	@Transactional
	public void deactivate(Long id) {
		Product product = findProduct(id);
		product.setActive(false);
	}

	@Transactional(readOnly = true)
	public List<ProductResponse> lowStock() {
		return inventoryItemRepository.findLowStockItems().stream()
				.map(inventory -> productMapper.toResponse(inventory.getProduct(), inventory))
				.toList();
	}

	private Product findProduct(Long id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
	}

	private InventoryItem findInventory(Long productId) {
		return inventoryItemRepository.findByProductId(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));
	}

	private int defaultInt(Integer value, int defaultValue) {
		return value == null ? defaultValue : value;
	}
}
