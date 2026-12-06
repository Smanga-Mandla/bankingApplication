package za.co.mandla.bankingapi.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.mandla.bankingapi.dto.CustomerRequest;
import za.co.mandla.bankingapi.dto.CustomerResponse;
import za.co.mandla.bankingapi.entity.Customer;
import za.co.mandla.bankingapi.exception.DuplicateResourceException;
import za.co.mandla.bankingapi.exception.ResourceNotFoundException;
import za.co.mandla.bankingapi.repository.CustomerRepository;

@Service
public class CustomerServiceImpl implements CustomerService {

	private final CustomerRepository customerRepository;

	public CustomerServiceImpl(CustomerRepository customerRepository) {
		this.customerRepository = customerRepository;
	}

	@Override
	@Transactional
	public CustomerResponse createCustomer(CustomerRequest request) {
		if (customerRepository.existsByEmail(request.email())) {
			throw new DuplicateResourceException("Customer", "email", request.email());
		}
		if (customerRepository.existsByNationalId(request.nationalId())) {
			throw new DuplicateResourceException("Customer", "nationalId", request.nationalId());
		}

		Customer customer = Customer.create(
				request.firstName(),
				request.lastName(),
				request.email(),
				request.phoneNumber(),
				request.nationalId()
		);
		return toResponse(customerRepository.save(customer));
	}

	@Override
	@Transactional(readOnly = true)
	public CustomerResponse getCustomerById(Long id) {
		return toResponse(findCustomerById(id));
	}

	@Override
	@Transactional(readOnly = true)
	public List<CustomerResponse> getAllCustomers() {
		return customerRepository.findAll()
				.stream()
				.map(this::toResponse)
				.toList();
	}

	@Override
	@Transactional
	public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
		Customer customer = findCustomerById(id);

		customerRepository.findByEmail(request.email())
				.filter(existing -> !existing.getId().equals(customer.getId()))
				.ifPresent(existing -> {
					throw new DuplicateResourceException("Customer", "email", request.email());
				});
		customerRepository.findByNationalId(request.nationalId())
				.filter(existing -> !existing.getId().equals(customer.getId()))
				.ifPresent(existing -> {
					throw new DuplicateResourceException("Customer", "nationalId", request.nationalId());
				});

		applyRequest(customer, request);
		return toResponse(customerRepository.save(customer));
	}

	@Override
	@Transactional
	public void deleteCustomer(Long id) {
		customerRepository.delete(findCustomerById(id));
	}

	private Customer findCustomerById(Long id) {
		return customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
	}

	private void applyRequest(Customer customer, CustomerRequest request) {
		customer.setFirstName(request.firstName());
		customer.setLastName(request.lastName());
		customer.setEmail(request.email());
		customer.setPhoneNumber(request.phoneNumber());
		customer.setNationalId(request.nationalId());
	}

	private CustomerResponse toResponse(Customer customer) {
		return new CustomerResponse(
				customer.getId(),
				customer.getFirstName(),
				customer.getLastName(),
				customer.getEmail(),
				customer.getPhoneNumber(),
				customer.getNationalId(),
				customer.getCreatedAt(),
				customer.getUpdatedAt()
		);
	}
}
