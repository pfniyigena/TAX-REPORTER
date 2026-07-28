package nika.tax.reporter.oracle.job;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.oracle.dto.CustomerDepositDto;
import nika.tax.reporter.oracle.repository.OracleCustomerDepositRepository;
import nika.tax.reporter.postgres.domain.CustomerDeposit;
import nika.tax.reporter.postgres.domain.v2.Customer;
import nika.tax.reporter.postgres.repository.v2.CustomerDepositRepositoryV2;
import nika.tax.reporter.postgres.repository.v2.CustomerRepositoryV2;

@Configuration
@Slf4j
public class OracleJdbcCustomerDepositJob {
	private final OracleCustomerDepositRepository oracleCustomerDepositRepository;
	private final CustomerDepositRepositoryV2 customerDepositRepositoryV2;
	private final CustomerRepositoryV2 customerRepository;
	@Value("${maintenace.start.date}")
	private String startDate;
	@Value("${maintenace.end.date}")
	private String endDate;
	@Value("${maintenace.mode.enabled}")
	private boolean isMaintenanceMode;
	private final ZoneId zoneId;

	public OracleJdbcCustomerDepositJob(OracleCustomerDepositRepository oracleCardTransactionRepository,
			CustomerDepositRepositoryV2 customerDepositRepositoryV2, ZoneId zoneId,
			CustomerRepositoryV2 customerRepository) {
		this.oracleCustomerDepositRepository = oracleCardTransactionRepository;
		this.customerDepositRepositoryV2 = customerDepositRepositoryV2;
		this.customerRepository = customerRepository;
		this.zoneId = zoneId;
	}

	@Scheduled(cron = "${deposit.pull.cron.expression}")
	void readCardTransaction() {
		LocalDate date = LocalDate.now(zoneId);
		LocalDateTime start = date.atStartOfDay();
		LocalDateTime end = date.plusDays(1).atStartOfDay();
		log.info("READING DEPOSIT TRANSACTIONS FROM ORACLE DATABASE BETWEEN {} AND {}", start, end);
		var transactions = oracleCustomerDepositRepository.findTodayTransaction(start, end);
		log.info("Found {} deposit transactions from Oracle database between {} and {}", transactions.size(), start, end);

		try {
			for (CustomerDepositDto transaction : transactions) {
				handleCardTransactionWithMachineId(transaction);
			}

		} catch (Exception e) {
			log.error("Error reading deposit transactions from Oracle database", e);
		}
		log.info(
				"=======END IF READING DEPOSIT TRANSACTION FROM ORACLE DATABASE BETWEEN {} AND {} FOR CARD TRANSACTIONS:{} ",
				start, end, transactions.size());

	}

	@Scheduled(cron = "${deposit.maintenance.cron.expression}")
	void readCardTransactionInMaintenanceMode() {
		log.info("READING DEPOSIT TRANSACTION FROM ORACLE DATABASE IN MAINTENANCE MODE BETWEEN {} AND {}", startDate,
				endDate);
		if (!isMaintenanceMode) {
			log.info("Maintenance mode is disabled. Skipping card transaction reading.");
			return;
		}
		var transactions = oracleCustomerDepositRepository.findAllForMaintenace(startDate, endDate);
		try {
			for (CustomerDepositDto transaction : transactions) {
				handleCardTransactionWithMachineId(transaction);
			}

		} catch (Exception e) {
			log.error("Error reading card transactions from Oracle database", e);
		}
		log.info(
				"========END OF READING DEPOSIT TRANSACTION FROM ORACLE DATABASE IN MAINTENANCE MODE BETWEEN {} AND {} FOR CARD TRANSACTIONS:{}",
				startDate, endDate, transactions.size());
	}

	void handleCardTransactionWithMachineId(CustomerDepositDto transaction) {
		log.info("Handling card transaction: {}", transaction);
		Customer customer = customerRepository.getByClientId(transaction.getClientId()).orElseGet(() -> {
			log.warn("Customer  not found for posId: {}, posName: {}", transaction.getClientId(),
					transaction.getClientName());

			Customer newCustomer = transaction.toCustomerEntity();
			return customerRepository.save(newCustomer);
		});

		customerDepositRepositoryV2.getByTransactionGuid(transaction.getTransactionGuid()).ifPresentOrElse(
				existingTransaction -> log.info("Card transaction already exists: {}", existingTransaction), () -> {
					CustomerDeposit newTransaction = transaction.toCustomerDepositEntity();

					newTransaction.setCustomer(customer); // if relationship exists

					newTransaction = customerDepositRepositoryV2.save(newTransaction);
					log.info("Saved new deposit transaction: {}", newTransaction);
				});
	}
}
