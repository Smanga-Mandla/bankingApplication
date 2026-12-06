package za.co.mandla.bankingapi.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import za.co.mandla.bankingapi.entity.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {

	Optional<Account> findByAccountNumber(String accountNumber);

	boolean existsByAccountNumber(String accountNumber);

	List<Account> findByCustomerId(Long customerId);

	boolean existsByIdAndCustomerId(Long accountId, Long customerId);
}
