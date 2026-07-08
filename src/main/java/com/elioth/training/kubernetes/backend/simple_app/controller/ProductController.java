package com.elioth.training.kubernetes.backend.simple_app.controller;

import com.elioth.training.kubernetes.backend.simple_app.domain.ProductType;
import com.elioth.training.kubernetes.backend.simple_app.dto.InventoryAdjustmentRequest;
import com.elioth.training.kubernetes.backend.simple_app.dto.ProductRequest;
import com.elioth.training.kubernetes.backend.simple_app.dto.ProductResponse;
import com.elioth.training.kubernetes.backend.simple_app.service.ProductService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

	private final ProductService productService;

	@GetMapping
	public List<ProductResponse> search(
			@RequestParam(required = false) String query,
			@RequestParam(required = false) ProductType type,
			@RequestParam(defaultValue = "true") boolean activeOnly) {
		return productService.search(query, type, activeOnly);
	}

	@GetMapping("/low-stock")
	public List<ProductResponse> lowStock() {
		return productService.lowStock();
	}

	@GetMapping("/{id}")
	public ProductResponse getById(@PathVariable Long id) {
		return productService.getById(id);
	}

	@PostMapping
	public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
		ProductResponse product = productService.create(request);
		return ResponseEntity.created(URI.create("/api/products/" + product.id())).body(product);
	}

	@PutMapping("/{id}")
	public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
		return productService.update(id, request);
	}

	@PatchMapping("/{id}/inventory")
	public ProductResponse adjustInventory(
			@PathVariable Long id,
			@Valid @RequestBody InventoryAdjustmentRequest request) {
		return productService.adjustInventory(id, request.quantityChange());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deactivate(@PathVariable Long id) {
		productService.deactivate(id);
		return ResponseEntity.noContent().build();
	}
}
