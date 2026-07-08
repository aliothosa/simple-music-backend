package com.elioth.training.kubernetes.backend.simple_app.repository;

import com.elioth.training.kubernetes.backend.simple_app.domain.Customer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

	boolean existsByEmail(String email);

	Optional<Customer> findByEmail(String email);
}
