package nika.tax.reporter.postgres.repository.v2;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import nika.tax.reporter.postgres.domain.CustomerDeposit;

public interface CustomerDepositRepositoryV2
		extends JpaRepository<CustomerDeposit, UUID>, JpaSpecificationExecutor<CustomerDeposit> {
	Optional<CustomerDeposit> getByTransactionGuid(String transactionGuid);

	List<CustomerDeposit> getByProcessed(Boolean processed);

	@Query("""
			    SELECT e
			    FROM CustomerDeposit e
			    WHERE e.stampData IS NULL
			       OR e.stampData = ''
			""")
	List<CustomerDeposit> findNullOrEmpty();

	List<CustomerDeposit> findAllByStampDataIsNotNullOrderByDateTimeTransactionAsc();

	List<CustomerDeposit> findByCustomerIdAndCurrentBalanceGreaterThanOrderByDateTimeTransactionAsc(UUID customerId,
			BigDecimal currentBalance);
}
