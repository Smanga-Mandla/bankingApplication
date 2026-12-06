package za.co.mandla.bankingapi.service;

import java.util.List;
import za.co.mandla.bankingapi.dto.CustomerRequest;
import za.co.mandla.bankingapi.dto.CustomerResponse;

public interface CustomerService {

	CustomerResponse createCustomer(CustomerRequest request);

	CustomerResponse getCustomerById(Long id);

	List<CustomerResponse> getAllCustomers();

	CustomerResponse updateCustomer(Long id, CustomerRequest request);

	void deleteCustomer(Long id);
}
