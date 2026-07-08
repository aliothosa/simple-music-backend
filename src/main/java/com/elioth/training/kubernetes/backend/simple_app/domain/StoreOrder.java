package com.elioth.training.kubernetes.backend.simple_app.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "store_orders")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreOrder {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@Builder.Default
	private OrderStatus status = OrderStatus.PLACED;

	@Column(nullable = false)
	private Instant placedAt;

	@Column(nullable = false, precision = 10, scale = 2)
	@Builder.Default
	private BigDecimal total = BigDecimal.ZERO;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	@Builder.Default
	private List<OrderItem> items = new ArrayList<>();

	public void addItem(Product product, int quantity) {
		OrderItem item = OrderItem.builder()
				.order(this)
				.product(product)
				.quantity(quantity)
				.unitPrice(product.getPrice())
				.lineTotal(product.getPrice().multiply(BigDecimal.valueOf(quantity)))
				.build();
		items.add(item);
		recalculateTotal();
	}

	public void recalculateTotal() {
		total = items.stream()
				.map(OrderItem::getLineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	@PrePersist
	void placed() {
		placedAt = Instant.now();
	}
}
