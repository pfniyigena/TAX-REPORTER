package nika.tax.reporter.postgres.repository.v2;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

	@Query("""
			    SELECT d
			    FROM CustomerDeposit d
			    WHERE d.customer.id = :customerId
			      AND d.currentBalance > :balance
			      AND d.stampData IS NOT NULL
			      AND TRIM(d.stampData) <> ''
			    ORDER BY d.dateTimeTransaction ASC
			""")
	List<CustomerDeposit> findAvailableDeposits(@Param("customerId") UUID customerId,
			@Param("balance") BigDecimal balance);
}
