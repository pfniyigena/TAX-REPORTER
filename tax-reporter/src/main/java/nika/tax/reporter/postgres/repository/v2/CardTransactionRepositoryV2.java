package nika.tax.reporter.postgres.repository.v2;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import nika.tax.reporter.postgres.domain.CardTransaction;

public interface CardTransactionRepositoryV2
        extends JpaRepository<CardTransaction, UUID>, JpaSpecificationExecutor<CardTransaction> {
	Optional<CardTransaction> getByTransactionGuid(String transactionGuid);

	List<CardTransaction> getByProcessed(Boolean processed);

	List<CardTransaction> getBySdcIdAndProcessedOrderByDateTimeTransactionAsc(String sdcId, Boolean processed);
}
