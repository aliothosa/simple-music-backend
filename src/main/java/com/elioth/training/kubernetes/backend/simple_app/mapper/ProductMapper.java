package com.elioth.training.kubernetes.backend.simple_app.mapper;

import com.elioth.training.kubernetes.backend.simple_app.domain.InventoryItem;
import com.elioth.training.kubernetes.backend.simple_app.domain.Product;
import com.elioth.training.kubernetes.backend.simple_app.dto.ProductRequest;
import com.elioth.training.kubernetes.backend.simple_app.dto.ProductResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

	public Product toEntity(ProductRequest request) {
		Product product = new Product();
		apply(product, request);
		product.setActive(true);
		return product;
	}

	public void apply(Product product, ProductRequest request) {
		product.setSku(request.sku());
		product.setName(request.name());
		product.setDescription(request.description());
		product.setType(request.type());
		product.setPrice(request.price());
		product.setArtist(request.artist());
		product.setLabelName(request.labelName());
		product.setReleaseYear(request.releaseYear());
		product.setFormatDetails(request.formatDetails());
		product.setBrand(request.brand());
		product.setModel(request.model());
		product.setInstrumentFamily(request.instrumentFamily());
		product.setMerchandiseSize(request.merchandiseSize());
	}

	public ProductResponse toResponse(Product product, InventoryItem inventory) {
		return new ProductResponse(
				product.getId(),
				product.getSku(),
				product.getName(),
				product.getDescription(),
				product.getType(),
				product.getPrice(),
				product.isActive(),
				product.getArtist(),
				product.getLabelName(),
				product.getReleaseYear(),
				product.getFormatDetails(),
				product.getBrand(),
				product.getModel(),
				product.getInstrumentFamily(),
				product.getMerchandiseSize(),
				inventory.getQuantityOnHand(),
				inventory.getReorderThreshold(),
				inventory.isLowStock(),
				inventory.getLocation(),
				inventory.getUpdatedAt());
	}
}
