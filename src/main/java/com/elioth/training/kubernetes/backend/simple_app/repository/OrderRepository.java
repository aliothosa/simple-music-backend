package com.elioth.training.kubernetes.backend.simple_app.repository;

import com.elioth.training.kubernetes.backend.simple_app.domain.StoreOrder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<StoreOrder, Long> {

	@Override
	@EntityGraph(attributePaths = {"customer", "items", "items.product"})
	Optional<StoreOrder> findById(Long id);

	@EntityGraph(attributePaths = {"customer", "items", "items.product"})
	List<StoreOrder> findByCustomerIdOrderByPlacedAtDesc(Long customerId);
}
