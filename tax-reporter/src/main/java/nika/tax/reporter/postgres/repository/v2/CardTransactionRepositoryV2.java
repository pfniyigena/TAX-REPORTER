package nika.tax.reporter.postgres.repository.v2;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import nika.tax.reporter.postgres.domain.CardTransaction;
import nika.tax.reporter.postgres.domain.v2.Customer;

public interface CardTransactionRepositoryV2
		extends JpaRepository<CardTransaction, UUID>, JpaSpecificationExecutor<CardTransaction> {
	Optional<CardTransaction> getByTransactionGuid(String transactionGuid);

	List<CardTransaction> getByProcessed(Boolean processed);

	List<CardTransaction> getBySdcIdAndProcessedOrderByDateTimeTransactionAsc(String sdcId, Boolean processed);

	@Modifying
	@Transactional
	@Query(value = """
			UPDATE card_transaction
			SET processed = FALSE
			WHERE processed = TRUE
			  AND success = FALSE
			""", nativeQuery = true)
	int resetProcessedTransactions();
	List<CardTransaction> getByCustomerIdAndAllocatedOrderByDateTimeTransactionAsc(UUID customerId, Boolean allocated);
	
}
