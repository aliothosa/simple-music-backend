package com.elioth.training.kubernetes.backend.simple_app.domain;

import com.elioth.training.kubernetes.backend.simple_app.exception.BusinessRuleException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inventory_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id", nullable = false, unique = true)
	private Product product;

	@Column(nullable = false)
	private int quantityOnHand;

	@Column(nullable = false)
	private int reorderThreshold;

	@Column(nullable = false)
	private String location;

	@Column(nullable = false)
	private Instant updatedAt;

	public void adjustQuantity(int quantityChange) {
		int newQuantity = quantityOnHand + quantityChange;
		if (newQuantity < 0) {
			throw new BusinessRuleException("Inventory cannot be reduced below zero");
		}
		quantityOnHand = newQuantity;
	}

	public boolean isLowStock() {
		return quantityOnHand <= reorderThreshold;
	}

	@PrePersist
	@PreUpdate
	void touch() {
		updatedAt = Instant.now();
	}
}
