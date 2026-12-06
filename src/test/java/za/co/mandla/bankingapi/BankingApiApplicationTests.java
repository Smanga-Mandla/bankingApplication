package za.co.mandla.bankingapi;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import za.co.mandla.bankingapi.controller.CustomerController;
import za.co.mandla.bankingapi.dto.CustomerResponse;
import za.co.mandla.bankingapi.exception.DuplicateResourceException;
import za.co.mandla.bankingapi.exception.ResourceNotFoundException;
import za.co.mandla.bankingapi.service.CustomerService;

@WebMvcTest(CustomerController.class)
class BankingApiApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CustomerService customerService;

	private final CustomerResponse customer = new CustomerResponse(
			1L,
			"Ada",
			"Lovelace",
			"ada@example.com",
			"+27123456789",
			"ID-123",
			LocalDateTime.parse("2026-01-01T10:00:00"),
			LocalDateTime.parse("2026-01-01T10:00:00")
	);

	@Test
	void createCustomerReturnsCreatedResponse() throws Exception {
		when(customerService.createCustomer(any())).thenReturn(customer);

		mockMvc.perform(post("/api/v1/customers")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validRequest()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.email").value("ada@example.com"));
	}

	@Test
	void invalidCustomerRequestReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/api/v1/customers")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"firstName":"Ada","lastName":"Lovelace","email":"not-an-email",
								"phoneNumber":"+27123456789","nationalId":"ID-123"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.email").exists());
	}

	@Test
	void getCustomerReturnsNotFoundWhenIdDoesNotExist() throws Exception {
		when(customerService.getCustomerById(99L))
				.thenThrow(new ResourceNotFoundException("Customer", "id", 99L));

		mockMvc.perform(get("/api/v1/customers/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Customer not found with id: 99"));
	}

	@Test
	void getAllCustomersReturnsEmptyListWhenNoneExist() throws Exception {
		when(customerService.getAllCustomers()).thenReturn(List.of());

		mockMvc.perform(get("/api/v1/customers"))
				.andExpect(status().isOk())
				.andExpect(content().json("[]"));
	}

	@Test
	void updateCustomerReturnsOkResponse() throws Exception {
		when(customerService.updateCustomer(eq(1L), any())).thenReturn(customer);

		mockMvc.perform(put("/api/v1/customers/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validRequest()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	void deleteCustomerReturnsNoContent() throws Exception {
		mockMvc.perform(delete("/api/v1/customers/1"))
				.andExpect(status().isNoContent());

		verify(customerService).deleteCustomer(1L);
	}

	@Test
	void duplicateCustomerReturnsConflictWithoutExposingEmail() throws Exception {
		when(customerService.createCustomer(any()))
				.thenThrow(new DuplicateResourceException("Customer", "email", "ada@example.com"));

		mockMvc.perform(post("/api/v1/customers")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validRequest()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Customer already exists with email"))
				.andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.not(
						org.hamcrest.Matchers.containsString("ada@example.com")
				)));
	}

	private String validRequest() {
		return """
				{"firstName":"Ada","lastName":"Lovelace","email":"ada@example.com",
				"phoneNumber":"+27123456789","nationalId":"ID-123"}
				""";
	}
}
