package nika.tax.reporter.postgres.repository.v2;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import nika.tax.reporter.postgres.domain.v2.Customer;


public interface CustomerRepositoryV2
        extends JpaRepository<Customer, UUID>, JpaSpecificationExecutor<Customer> {
	
	Optional<Customer> getByClientId(Integer clientId);
}
