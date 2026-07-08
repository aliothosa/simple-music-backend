package com.elioth.training.kubernetes.backend.simple_app.controller;

import com.elioth.training.kubernetes.backend.simple_app.dto.CustomerRequest;
import com.elioth.training.kubernetes.backend.simple_app.dto.CustomerResponse;
import com.elioth.training.kubernetes.backend.simple_app.service.CustomerService;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

	private final CustomerService customerService;

	@GetMapping("/{id}")
	public CustomerResponse getById(@PathVariable Long id) {
		return customerService.getById(id);
	}

	@PostMapping
	public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
		CustomerResponse customer = customerService.create(request);
		return ResponseEntity.created(URI.create("/api/customers/" + customer.id())).body(customer);
	}
}
