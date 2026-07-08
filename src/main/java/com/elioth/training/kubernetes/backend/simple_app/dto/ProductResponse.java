package com.elioth.training.kubernetes.backend.simple_app.dto;

import com.elioth.training.kubernetes.backend.simple_app.domain.InstrumentFamily;
import com.elioth.training.kubernetes.backend.simple_app.domain.ProductType;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
		Long id,
		String sku,
		String name,
		String description,
		ProductType type,
		BigDecimal price,
		boolean active,
		String artist,
		String labelName,
		Integer releaseYear,
		String formatDetails,
		String brand,
		String model,
		InstrumentFamily instrumentFamily,
		String merchandiseSize,
		int quantityOnHand,
		int reorderThreshold,
		boolean lowStock,
		String location,
		Instant inventoryUpdatedAt) {
}
