package za.co.mandla.bankingapi.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import za.co.mandla.bankingapi.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

	boolean existsByEmail(String email);

	boolean existsByNationalId(String nationalId);

	Optional<Customer> findByEmail(String email);

	Optional<Customer> findByNationalId(String nationalId);
}
