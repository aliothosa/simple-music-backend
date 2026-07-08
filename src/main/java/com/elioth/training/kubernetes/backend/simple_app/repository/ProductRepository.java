package com.elioth.training.kubernetes.backend.simple_app.repository;

import com.elioth.training.kubernetes.backend.simple_app.domain.Product;
import com.elioth.training.kubernetes.backend.simple_app.domain.ProductType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

	boolean existsBySku(String sku);

	Optional<Product> findBySku(String sku);

	@Query("""
			select p from Product p
			where (:type is null or p.type = :type)
				and (:activeOnly = false or p.active = true)
				and (:query is null
					or lower(p.name) like lower(concat('%', :query, '%'))
					or lower(p.description) like lower(concat('%', :query, '%'))
					or lower(coalesce(p.artist, '')) like lower(concat('%', :query, '%'))
					or lower(coalesce(p.brand, '')) like lower(concat('%', :query, '%')))
			order by p.name
			""")
	List<Product> search(
			@Param("query") String query,
			@Param("type") ProductType type,
			@Param("activeOnly") boolean activeOnly);
}
