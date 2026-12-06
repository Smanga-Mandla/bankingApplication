package za.co.mandla.bankingapi.dto;

import java.time.LocalDateTime;

public record CustomerResponse(
		Long id,
		String firstName,
		String lastName,
		String email,
		String phoneNumber,
		String nationalId,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
) {
}
