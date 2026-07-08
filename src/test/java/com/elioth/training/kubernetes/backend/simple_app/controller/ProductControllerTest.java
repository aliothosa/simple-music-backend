package com.elioth.training.kubernetes.backend.simple_app.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.elioth.training.kubernetes.backend.simple_app.domain.InventoryItem;
import com.elioth.training.kubernetes.backend.simple_app.domain.Product;
import com.elioth.training.kubernetes.backend.simple_app.domain.ProductType;
import com.elioth.training.kubernetes.backend.simple_app.repository.CustomerRepository;
import com.elioth.training.kubernetes.backend.simple_app.repository.InventoryItemRepository;
import com.elioth.training.kubernetes.backend.simple_app.repository.OrderRepository;
import com.elioth.training.kubernetes.backend.simple_app.repository.ProductRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductControllerTest {

	@Autowired
	private MockMvc mockMvc;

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
	void createsProduct() throws Exception {
		mockMvc.perform(post("/api/products")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "sku": "VINYL-LOVE-SUPREME",
								  "name": "A Love Supreme Vinyl",
								  "description": "180g vinyl pressing",
								  "type": "VINYL",
								  "price": 31.99,
								  "artist": "John Coltrane",
								  "labelName": "Impulse!",
								  "releaseYear": 1965,
								  "formatDetails": "LP",
								  "initialQuantity": 7,
								  "reorderThreshold": 2,
								  "location": "Vinyl bins"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/api/products/")))
				.andExpect(jsonPath("$.sku").value("VINYL-LOVE-SUPREME"))
				.andExpect(jsonPath("$.quantityOnHand").value(7));
	}

	@Test
	void returnsValidationErrorsForInvalidProduct() throws Exception {
		mockMvc.perform(post("/api/products")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "sku": "",
								  "name": "",
								  "description": "",
								  "type": "CD",
								  "price": 0
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Request validation failed"))
				.andExpect(jsonPath("$.validationErrors.sku").exists())
				.andExpect(jsonPath("$.validationErrors.price").exists());
	}

	@Test
	void searchesProductsAndAdjustsInventory() throws Exception {
		Product product = productRepository.save(Product.builder()
				.sku("ACC-CABLE-10")
				.name("10 ft Instrument Cable")
				.description("Low-noise instrument cable")
				.type(ProductType.ACCESSORY)
				.price(new BigDecimal("14.99"))
				.brand("Hosa")
				.active(true)
				.build());
		inventoryItemRepository.save(InventoryItem.builder()
				.product(product)
				.quantityOnHand(3)
				.reorderThreshold(2)
				.location("Counter")
				.build());

		mockMvc.perform(get("/api/products").param("query", "cable"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].sku").value("ACC-CABLE-10"));

		mockMvc.perform(patch("/api/products/{id}/inventory", product.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"quantityChange\": 5}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.quantityOnHand").value(8))
				.andExpect(jsonPath("$.lowStock").value(false));
	}
}
