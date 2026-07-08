package com.elioth.training.kubernetes.backend.simple_app.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "products")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 40)
	private String sku;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, length = 1200)
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private ProductType type;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal price;

	@Column(nullable = false)
	@Builder.Default
	private boolean active = true;

	private String artist;

	private String labelName;

	private Integer releaseYear;

	private String formatDetails;

	private String brand;

	private String model;

	@Enumerated(EnumType.STRING)
	@Column(length = 20)
	private InstrumentFamily instrumentFamily;

	private String merchandiseSize;

	@OneToOne(mappedBy = "product")
	private InventoryItem inventoryItem;
}
