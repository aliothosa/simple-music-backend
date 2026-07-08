package com.elioth.training.kubernetes.backend.simple_app.mapper;

import com.elioth.training.kubernetes.backend.simple_app.domain.Customer;
import com.elioth.training.kubernetes.backend.simple_app.dto.CustomerRequest;
import com.elioth.training.kubernetes.backend.simple_app.dto.CustomerResponse;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

	public Customer toEntity(CustomerRequest request) {
		Customer customer = new Customer();
		customer.setName(request.name());
		customer.setEmail(request.email());
		customer.setPhone(request.phone());
		return customer;
	}

	public CustomerResponse toResponse(Customer customer) {
		return new CustomerResponse(
				customer.getId(),
				customer.getName(),
				customer.getEmail(),
				customer.getPhone(),
				customer.getCreatedAt());
	}
}
