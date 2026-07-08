package com.elioth.training.kubernetes.backend.simple_app.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.elioth.training.kubernetes.backend.simple_app.domain.InstrumentFamily;
import com.elioth.training.kubernetes.backend.simple_app.domain.InventoryItem;
import com.elioth.training.kubernetes.backend.simple_app.domain.Product;
import com.elioth.training.kubernetes.backend.simple_app.domain.ProductType;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProductRepositoryTest {

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private InventoryItemRepository inventoryItemRepository;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private CustomerRepository customerRepository;

	@BeforeEach
	void cleanDatabase() {
		orderRepository.deleteAll();
		inventoryItemRepository.deleteAll();
		productRepository.deleteAll();
		customerRepository.deleteAll();
	}

	@Test
	void searchesByTypeAndTextAcrossMusicSpecificFields() {
		Product vinyl = saveProduct("VINYL-OK-COMPUTER", "OK Computer Vinyl", ProductType.VINYL,
				"Radiohead", null, InstrumentFamily.MEDIA, true);
		saveProduct("GTR-JAZZMASTER", "Player Jazzmaster", ProductType.GUITAR,
				null, "Fender", InstrumentFamily.STRINGS, true);

		assertThat(productRepository.search("radio", ProductType.VINYL, true))
				.extracting(Product::getId)
				.containsExactly(vinyl.getId());
	}

	@Test
	void lowStockQueryReturnsItemsAtOrBelowThreshold() {
		Product low = saveProduct("ACC-PICKS", "Celluloid Picks", ProductType.ACCESSORY,
				null, "Dunlop", InstrumentFamily.ACCESSORY, true);
		Product stocked = saveProduct("CD-ABBEY", "Abbey Road CD", ProductType.CD,
				"The Beatles", null, InstrumentFamily.MEDIA, true);
		inventoryItemRepository.save(inventory(low, 2, 3));
		inventoryItemRepository.save(inventory(stocked, 10, 3));

		assertThat(inventoryItemRepository.findLowStockItems())
				.extracting(item -> item.getProduct().getSku())
				.containsExactly("ACC-PICKS");
	}

	private Product saveProduct(
			String sku,
			String name,
			ProductType type,
			String artist,
			String brand,
			InstrumentFamily family,
			boolean active) {
		return productRepository.save(Product.builder()
				.sku(sku)
				.name(name)
				.description(name + " description")
				.type(type)
				.price(new BigDecimal("19.99"))
				.artist(artist)
				.brand(brand)
				.instrumentFamily(family)
				.active(active)
				.build());
	}

	private InventoryItem inventory(Product product, int quantity, int threshold) {
		return InventoryItem.builder()
				.product(product)
				.quantityOnHand(quantity)
				.reorderThreshold(threshold)
				.location("Test shelf")
				.build();
	}
}
