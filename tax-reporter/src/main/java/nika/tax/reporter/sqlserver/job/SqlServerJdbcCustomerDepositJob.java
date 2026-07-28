package nika.tax.reporter.sqlserver.job;

import java.util.Optional;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.postgres.domain.CustomerDeposit;
import nika.tax.reporter.postgres.repository.v2.CustomerDepositRepositoryV2;
import nika.tax.reporter.sqlserver.service.StampLookupService;

@Configuration
@Slf4j
public class SqlServerJdbcCustomerDepositJob {
	private final CustomerDepositRepositoryV2 customerDepositRepositoryV2;
	private final StampLookupService stampLookupService;

	public SqlServerJdbcCustomerDepositJob(CustomerDepositRepositoryV2 customerDepositRepositoryV2,
			StampLookupService stampLookupService) {
		this.customerDepositRepositoryV2 = customerDepositRepositoryV2;
		this.stampLookupService = stampLookupService;
	}

	@Scheduled(cron = "${stamp.pull.cron.expression}")
	void readCardTransaction() {
		var transactions = customerDepositRepositoryV2.findNullOrEmpty();

		try {
			for (CustomerDeposit transaction : transactions) {
				handleCardTransactionWithMachineId(transaction);
			}

		} catch (Exception e) {
			log.error("Error reading deposit transactions from Oracle database", e);
		}

	}

	void handleCardTransactionWithMachineId(CustomerDeposit transaction) {

		
		 Optional<String> stampData = stampLookupService.findStampDataBySapReference(transaction.getSapReference());
	        if (stampData.isEmpty()) {
	            return ;
	        }

	        transaction.setStampData(stampData.get());
	        customerDepositRepositoryV2.save(transaction);
	}
}
