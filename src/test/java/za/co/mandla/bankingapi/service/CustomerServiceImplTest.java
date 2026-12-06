package za.co.mandla.bankingapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import za.co.mandla.bankingapi.dto.CustomerRequest;
import za.co.mandla.bankingapi.dto.CustomerResponse;
import za.co.mandla.bankingapi.entity.Customer;
import za.co.mandla.bankingapi.exception.DuplicateResourceException;
import za.co.mandla.bankingapi.exception.ResourceNotFoundException;
import za.co.mandla.bankingapi.repository.CustomerRepository;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

	@Mock
	private CustomerRepository customerRepository;

	private CustomerServiceImpl customerService;

	@BeforeEach
	void setUp() {
		customerService = new CustomerServiceImpl(customerRepository);
	}

	@Test
	void createCustomerPersistsAndReturnsResponse() {
		CustomerRequest request = request("ada@example.com", "ID-123");
		when(customerRepository.existsByEmail(request.email())).thenReturn(false);
		when(customerRepository.existsByNationalId(request.nationalId())).thenReturn(false);
		when(customerRepository.save(org.mockito.ArgumentMatchers.any(Customer.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		CustomerResponse response = customerService.createCustomer(request);

		assertEquals(request.firstName(), response.firstName());
		assertEquals(request.email(), response.email());
		assertEquals(request.nationalId(), response.nationalId());
		verify(customerRepository).save(org.mockito.ArgumentMatchers.any(Customer.class));
	}

	@Test
	void createCustomerRejectsDuplicateEmail() {
		CustomerRequest request = request("ada@example.com", "ID-123");
		when(customerRepository.existsByEmail(request.email())).thenReturn(true);

		DuplicateResourceException exception = assertThrows(
				DuplicateResourceException.class,
				() -> customerService.createCustomer(request)
		);

		assertEquals("Customer already exists with email", exception.getMessage());
	}

	@Test
	void createCustomerRejectsDuplicateNationalId() {
		CustomerRequest request = request("ada@example.com", "ID-123");
		when(customerRepository.existsByEmail(request.email())).thenReturn(false);
		when(customerRepository.existsByNationalId(request.nationalId())).thenReturn(true);

		assertThrows(
				DuplicateResourceException.class,
				() -> customerService.createCustomer(request)
		);
	}

	@Test
	void updateCustomerAllowsExistingUniqueValuesForSameCustomer() {
		Customer customer = customer(7L, "ada@example.com", "ID-123");
		CustomerRequest request = request("ada@example.com", "ID-123");
		when(customerRepository.findById(7L)).thenReturn(Optional.of(customer));
		when(customerRepository.findByEmail(request.email())).thenReturn(Optional.of(customer));
		when(customerRepository.findByNationalId(request.nationalId())).thenReturn(Optional.of(customer));
		when(customerRepository.save(customer)).thenReturn(customer);

		CustomerResponse response = customerService.updateCustomer(7L, request);

		assertEquals(7L, response.id());
		assertEquals(request.firstName(), response.firstName());
		assertEquals(request.email(), response.email());
	}

	@Test
	void updateCustomerRejectsNationalIdOwnedByAnotherCustomer() {
		Customer customer = customer(7L, "ada@example.com", "ID-123");
		Customer otherCustomer = customer(8L, "grace@example.com", "ID-456");
		CustomerRequest request = request("ada@example.com", "ID-456");
		when(customerRepository.findById(7L)).thenReturn(Optional.of(customer));
		when(customerRepository.findByEmail(request.email())).thenReturn(Optional.of(customer));
		when(customerRepository.findByNationalId(request.nationalId())).thenReturn(Optional.of(otherCustomer));

		assertThrows(
				DuplicateResourceException.class,
				() -> customerService.updateCustomer(7L, request)
		);
	}

	@Test
	void updateCustomerRejectsEmailOwnedByAnotherCustomer() {
		Customer customer = customer(7L, "ada@example.com", "ID-123");
		Customer otherCustomer = customer(8L, "grace@example.com", "ID-456");
		CustomerRequest request = request("grace@example.com", "ID-123");
		when(customerRepository.findById(7L)).thenReturn(Optional.of(customer));
		when(customerRepository.findByEmail(request.email())).thenReturn(Optional.of(otherCustomer));

		assertThrows(
				DuplicateResourceException.class,
				() -> customerService.updateCustomer(7L, request)
		);
	}

	@Test
	void getCustomerByIdThrowsWhenCustomerIsMissing() {
		when(customerRepository.findById(99L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> customerService.getCustomerById(99L));
	}

	private CustomerRequest request(String email, String nationalId) {
		return new CustomerRequest("Ada", "Lovelace", email, "+27123456789", nationalId);
	}

	private Customer customer(Long id, String email, String nationalId) {
		Customer customer = Customer.create("Ada", "Lovelace", email, "+27123456789", nationalId);
		customer.setId(id);
		return customer;
	}
}
