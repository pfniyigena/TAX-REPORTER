package nika.tax.reporter.postgres.repository.v2;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import nika.tax.reporter.postgres.domain.DepositCardTransaction;
import nika.tax.reporter.postgres.repository.projection.TransactionAllocationRow;

public interface DepositCardTransactionRepositoryV2
		extends JpaRepository<DepositCardTransaction, UUID>, JpaSpecificationExecutor<DepositCardTransaction> {

	@Query("select a.transaction.id as transactionId, coalesce(sum(a.allocatedAmount), 0) as allocatedAmount "
			+ "from DepositCardTransaction a where a.customer.id = :customerId " + "group by a.transaction.id")
	List<TransactionAllocationRow> sumAllocatedAmountByTransactionForCustomer(@Param("customerId") UUID customerId);
}
