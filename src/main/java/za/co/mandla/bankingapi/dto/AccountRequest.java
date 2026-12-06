package za.co.mandla.bankingapi.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import za.co.mandla.bankingapi.entity.AccountType;

public record AccountRequest(
		@NotNull
		@Positive
		Long customerId,

		@NotNull
		AccountType accountType,

		@Pattern(regexp = "[A-Z]{3}")
		String currency
) {
	public AccountRequest {
		if (currency == null) {
			currency = "ZAR";
		}
	}
}
