package com.elioth.training.kubernetes.backend.simple_app.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.elioth.training.kubernetes.backend.simple_app.domain.Customer;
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
class OrderFlowIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private InventoryItemRepository inventoryItemRepository;

	@Autowired
	private OrderRepository orderRepository;

	private Customer customer;
	private Product cd;
	private Product strings;

	@BeforeEach
	void setUp() {
		orderRepository.deleteAll();
		inventoryItemRepository.deleteAll();
		productRepository.deleteAll();
		customerRepository.deleteAll();

		customer = customerRepository.save(Customer.builder()
				.name("Sam Rivera")
				.email("sam@example.com")
				.phone("555-2222")
				.build());
		cd = productRepository.save(product("CD-HEADHUNTERS", "Head Hunters CD", ProductType.CD, "11.99"));
		strings = productRepository.save(product("ACC-STRINGS-1046", "Electric Guitar Strings", ProductType.ACCESSORY, "7.50"));
		inventoryItemRepository.save(inventory(cd, 5));
		inventoryItemRepository.save(inventory(strings, 10));
	}

	@Test
	void placingOrderPersistsOrderAndReducesInventory() throws Exception {
		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerId": %d,
								  "items": [
								    {"productId": %d, "quantity": 1},
								    {"productId": %d, "quantity": 2}
								  ]
								}
								""".formatted(customer.getId(), cd.getId(), strings.getId())))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.customerId").value(customer.getId()))
				.andExpect(jsonPath("$.items.length()").value(2))
				.andExpect(jsonPath("$.total").value(26.99));

		mockMvc.perform(get("/api/products/{id}", cd.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.quantityOnHand").value(4));

		mockMvc.perform(get("/api/products/{id}", strings.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.quantityOnHand").value(8));
	}

	@Test
	void rejectsOrderWhenStockIsInsufficient() throws Exception {
		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerId": %d,
								  "items": [
								    {"productId": %d, "quantity": 6}
								  ]
								}
								""".formatted(customer.getId(), cd.getId())))
				.andExpect(status().isUnprocessableEntity())
				.andExpect(jsonPath("$.message").value("Insufficient stock for product: CD-HEADHUNTERS"));

		mockMvc.perform(get("/api/products/{id}", cd.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.quantityOnHand").value(5));
	}

	private Product product(String sku, String name, ProductType type, String price) {
		return Product.builder()
				.sku(sku)
				.name(name)
				.description(name + " description")
				.type(type)
				.price(new BigDecimal(price))
				.active(true)
				.build();
	}

	private InventoryItem inventory(Product product, int quantity) {
		return InventoryItem.builder()
				.product(product)
				.quantityOnHand(quantity)
				.reorderThreshold(1)
				.location("Test shelf")
				.build();
	}
}
