package com.elioth.training.kubernetes.backend.simple_app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.elioth.training.kubernetes.backend.simple_app.domain.InventoryItem;
import com.elioth.training.kubernetes.backend.simple_app.domain.Product;
import com.elioth.training.kubernetes.backend.simple_app.domain.ProductType;
import com.elioth.training.kubernetes.backend.simple_app.dto.ProductRequest;
import com.elioth.training.kubernetes.backend.simple_app.dto.ProductResponse;
import com.elioth.training.kubernetes.backend.simple_app.exception.BusinessRuleException;
import com.elioth.training.kubernetes.backend.simple_app.exception.DuplicateResourceException;
import com.elioth.training.kubernetes.backend.simple_app.mapper.ProductMapper;
import com.elioth.training.kubernetes.backend.simple_app.repository.InventoryItemRepository;
import com.elioth.training.kubernetes.backend.simple_app.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class ProductServiceTest {

	@Mock
	private ProductRepository productRepository;

	@Mock
	private InventoryItemRepository inventoryItemRepository;

	private ProductService productService;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		productService = new ProductService(productRepository, inventoryItemRepository, new ProductMapper());
	}

	@Test
	void createsProductWithInventory() {
		ProductRequest request = request("CD-KIND-OF-BLUE", "Kind of Blue CD", 12);
		when(productRepository.existsBySku(request.sku())).thenReturn(false);
		when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
			Product product = invocation.getArgument(0);
			product.setId(10L);
			return product;
		});
		when(inventoryItemRepository.save(any(InventoryItem.class))).thenAnswer(invocation -> {
			InventoryItem inventory = invocation.getArgument(0);
			inventory.setId(20L);
			return inventory;
		});

		ProductResponse response = productService.create(request);

		assertThat(response.id()).isEqualTo(10L);
		assertThat(response.sku()).isEqualTo("CD-KIND-OF-BLUE");
		assertThat(response.quantityOnHand()).isEqualTo(12);
		assertThat(response.reorderThreshold()).isEqualTo(4);
		verify(productRepository).save(any(Product.class));
		verify(inventoryItemRepository).save(any(InventoryItem.class));
	}

	@Test
	void rejectsDuplicateSkuWhenCreatingProduct() {
		ProductRequest request = request("DUPLICATE-SKU", "Duplicate", 1);
		when(productRepository.existsBySku(request.sku())).thenReturn(true);

		assertThatThrownBy(() -> productService.create(request))
				.isInstanceOf(DuplicateResourceException.class)
				.hasMessageContaining("DUPLICATE-SKU");

		verify(productRepository, never()).save(any(Product.class));
		verify(inventoryItemRepository, never()).save(any(InventoryItem.class));
	}

	@Test
	void rejectsInventoryAdjustmentBelowZero() {
		Product product = Product.builder()
				.id(1L)
				.sku("ACC-STRINGS")
				.name("Strings")
				.description("Electric guitar strings")
				.type(ProductType.ACCESSORY)
				.price(new BigDecimal("6.99"))
				.active(true)
				.build();
		InventoryItem inventory = InventoryItem.builder()
				.id(2L)
				.product(product)
				.quantityOnHand(2)
				.reorderThreshold(1)
				.location("Counter")
				.build();
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.of(inventory));

		assertThatThrownBy(() -> productService.adjustInventory(1L, -3))
				.isInstanceOf(BusinessRuleException.class)
				.hasMessageContaining("below zero");

		assertThat(inventory.getQuantityOnHand()).isEqualTo(2);
	}

	private ProductRequest request(String sku, String name, int initialQuantity) {
		return new ProductRequest(
				sku,
				name,
				"Compact disc release",
				ProductType.CD,
				new BigDecimal("14.99"),
				"Miles Davis",
				"Columbia",
				1959,
				"CD",
				null,
				null,
				null,
				null,
				initialQuantity,
				4,
				"CD wall");
	}
}
