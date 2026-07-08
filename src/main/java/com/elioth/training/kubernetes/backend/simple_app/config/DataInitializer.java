package com.elioth.training.kubernetes.backend.simple_app.config;

import com.elioth.training.kubernetes.backend.simple_app.domain.Customer;
import com.elioth.training.kubernetes.backend.simple_app.domain.InstrumentFamily;
import com.elioth.training.kubernetes.backend.simple_app.domain.InventoryItem;
import com.elioth.training.kubernetes.backend.simple_app.domain.Product;
import com.elioth.training.kubernetes.backend.simple_app.domain.ProductType;
import com.elioth.training.kubernetes.backend.simple_app.domain.StoreOrder;
import com.elioth.training.kubernetes.backend.simple_app.repository.CustomerRepository;
import com.elioth.training.kubernetes.backend.simple_app.repository.InventoryItemRepository;
import com.elioth.training.kubernetes.backend.simple_app.repository.OrderRepository;
import com.elioth.training.kubernetes.backend.simple_app.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

	private final ProductRepository productRepository;
	private final InventoryItemRepository inventoryItemRepository;
	private final CustomerRepository customerRepository;
	private final OrderRepository orderRepository;

	@Override
	@Transactional
	public void run(String... args) {
		if (productRepository.count() > 0) {
			return;
		}

		Product blueTrainCd = product("CD-BLUE-TRAIN", "Blue Train CD", ProductType.CD, "John Coltrane",
				"Blue Note", 1958, "Remastered CD", null, null, InstrumentFamily.MEDIA, "Classic hard bop album on CD.", "12.99");
		Product rumoursVinyl = product("VINYL-RUMOURS", "Rumours 180g Vinyl", ProductType.VINYL, "Fleetwood Mac",
				"Warner Records", 1977, "180g LP", null, null, InstrumentFamily.MEDIA, "Warm analog pressing of a classic record.", "29.99");
		Product strat = product("GTR-FENDER-STRAT-MIM", "Fender Player Stratocaster", ProductType.GUITAR, null,
				null, null, "Electric guitar", "Fender", "Player Stratocaster", InstrumentFamily.STRINGS,
				"Alder-body Stratocaster with three single-coil pickups.", "849.99");
		Product keyboard = product("INST-YAMAHA-P125", "Yamaha P-125 Digital Piano", ProductType.INSTRUMENT, null,
				null, null, "88 weighted keys", "Yamaha", "P-125", InstrumentFamily.KEYS,
				"Compact digital piano for stage, studio, and practice.", "699.99");
		Product strings = product("ACC-ERNIE-1046", "Ernie Ball Regular Slinky Strings", ProductType.ACCESSORY, null,
				null, null, "10-46 nickel wound", "Ernie Ball", "Regular Slinky", InstrumentFamily.ACCESSORY,
				"Balanced electric guitar string set.", "6.99");
		Product shirt = product("MERCH-STORE-TEE-M", "Music Store Logo Tee", ProductType.MERCHANDISE, null,
				null, null, "Cotton tee", "In-House", "Logo Tee", InstrumentFamily.APPAREL,
				"Soft black tee with the store logo.", "19.99");
		shirt.setMerchandiseSize("M");

		productRepository.saveAll(List.of(blueTrainCd, rumoursVinyl, strat, keyboard, strings, shirt));
		inventoryItemRepository.saveAll(List.of(
				inventory(blueTrainCd, 18, 4, "CD wall"),
				inventory(rumoursVinyl, 9, 3, "Vinyl bins"),
				inventory(strat, 3, 1, "Guitar room"),
				inventory(keyboard, 2, 1, "Keyboard display"),
				inventory(strings, 60, 12, "Counter rack"),
				inventory(shirt, 20, 5, "Merch shelf")));

		Customer customer = customerRepository.save(Customer.builder()
				.name("Maya Hernandez")
				.email("maya@example.com")
				.phone("+1-555-0101")
				.build());
		customerRepository.save(Customer.builder()
				.name("Noah Davis")
				.email("noah@example.com")
				.phone("+1-555-0102")
				.build());

		StoreOrder sampleOrder = StoreOrder.builder().customer(customer).build();
		sampleOrder.addItem(blueTrainCd, 1);
		sampleOrder.addItem(strings, 2);
		inventoryItemRepository.findByProductId(blueTrainCd.getId()).orElseThrow().adjustQuantity(-1);
		inventoryItemRepository.findByProductId(strings.getId()).orElseThrow().adjustQuantity(-2);
		orderRepository.save(sampleOrder);
	}

	private Product product(
			String sku,
			String name,
			ProductType type,
			String artist,
			String labelName,
			Integer releaseYear,
			String formatDetails,
			String brand,
			String model,
			InstrumentFamily family,
			String description,
			String price) {
		return Product.builder()
				.sku(sku)
				.name(name)
				.type(type)
				.artist(artist)
				.labelName(labelName)
				.releaseYear(releaseYear)
				.formatDetails(formatDetails)
				.brand(brand)
				.model(model)
				.instrumentFamily(family)
				.description(description)
				.price(new BigDecimal(price))
				.active(true)
				.build();
	}

	private InventoryItem inventory(Product product, int quantityOnHand, int reorderThreshold, String location) {
		return InventoryItem.builder()
				.product(product)
				.quantityOnHand(quantityOnHand)
				.reorderThreshold(reorderThreshold)
				.location(location)
				.build();
	}
}
