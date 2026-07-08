package com.elioth.training.kubernetes.backend.simple_app.service;

import com.elioth.training.kubernetes.backend.simple_app.domain.Customer;
import com.elioth.training.kubernetes.backend.simple_app.dto.CustomerRequest;
import com.elioth.training.kubernetes.backend.simple_app.dto.CustomerResponse;
import com.elioth.training.kubernetes.backend.simple_app.exception.DuplicateResourceException;
import com.elioth.training.kubernetes.backend.simple_app.exception.ResourceNotFoundException;
import com.elioth.training.kubernetes.backend.simple_app.mapper.CustomerMapper;
import com.elioth.training.kubernetes.backend.simple_app.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

	private final CustomerRepository customerRepository;
	private final CustomerMapper customerMapper;

	@Transactional
	public CustomerResponse create(CustomerRequest request) {
		if (customerRepository.existsByEmail(request.email())) {
			throw new DuplicateResourceException("Customer email already exists: " + request.email());
		}
		Customer customer = customerRepository.save(customerMapper.toEntity(request));
		return customerMapper.toResponse(customer);
	}

	@Transactional(readOnly = true)
	public CustomerResponse getById(Long id) {
		return customerMapper.toResponse(findCustomer(id));
	}

	Customer findCustomer(Long id) {
		return customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
	}
}
