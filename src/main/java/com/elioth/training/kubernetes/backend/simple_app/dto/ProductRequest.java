package com.elioth.training.kubernetes.backend.simple_app.dto;

import com.elioth.training.kubernetes.backend.simple_app.domain.InstrumentFamily;
import com.elioth.training.kubernetes.backend.simple_app.domain.ProductType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductRequest(
		@NotBlank @Size(max = 40) String sku,
		@NotBlank @Size(max = 255) String name,
		@NotBlank @Size(max = 1200) String description,
		@NotNull ProductType type,
		@NotNull @DecimalMin(value = "0.01") BigDecimal price,
		String artist,
		String labelName,
		@Min(1900) Integer releaseYear,
		String formatDetails,
		String brand,
		String model,
		InstrumentFamily instrumentFamily,
		String merchandiseSize,
		@Min(0) Integer initialQuantity,
		@Min(0) Integer reorderThreshold,
		String location) {
}
