package com.elioth.training.kubernetes.backend.simple_app.dto;

import jakarta.validation.constraints.NotNull;

public record InventoryAdjustmentRequest(
		@NotNull Integer quantityChange) {
}
