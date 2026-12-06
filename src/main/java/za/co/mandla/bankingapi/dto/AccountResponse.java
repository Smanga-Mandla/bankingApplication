package za.co.mandla.bankingapi.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import za.co.mandla.bankingapi.entity.AccountStatus;
import za.co.mandla.bankingapi.entity.AccountType;

public record AccountResponse(
		Long id,
		String accountNumber,
		AccountType accountType,
		BigDecimal balance,
		String currency,
		AccountStatus status,
		Long customerId,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
) {
}
