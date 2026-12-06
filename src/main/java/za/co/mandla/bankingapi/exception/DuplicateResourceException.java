package za.co.mandla.bankingapi.exception;

public class DuplicateResourceException extends RuntimeException {

	public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
		super("%s already exists with %s".formatted(resourceName, fieldName));
	}
}
