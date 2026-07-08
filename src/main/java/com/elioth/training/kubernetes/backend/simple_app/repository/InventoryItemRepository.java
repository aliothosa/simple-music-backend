package com.elioth.training.kubernetes.backend.simple_app.repository;

import com.elioth.training.kubernetes.backend.simple_app.domain.InventoryItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

	Optional<InventoryItem> findByProductId(Long productId);

	@Query("""
			select i from InventoryItem i
			join fetch i.product p
			where i.quantityOnHand <= i.reorderThreshold
			order by p.name
			""")
	List<InventoryItem> findLowStockItems();
}
