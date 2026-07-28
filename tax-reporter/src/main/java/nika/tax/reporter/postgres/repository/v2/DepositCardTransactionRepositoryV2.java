package nika.tax.reporter.postgres.repository.v2;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import nika.tax.reporter.postgres.domain.DepositCardTransaction;

public interface DepositCardTransactionRepositoryV2
		extends JpaRepository<DepositCardTransaction, UUID>, JpaSpecificationExecutor<DepositCardTransaction> {

}
