package nika.tax.reporter.oracle.job;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.oracle.dto.CardTransactionDto;
import nika.tax.reporter.oracle.repository.OracleCardTransactionRepository;
import nika.tax.reporter.postgres.domain.CardTransaction;
import nika.tax.reporter.postgres.domain.TerminalMachine;
import nika.tax.reporter.postgres.domain.v2.Customer;
import nika.tax.reporter.postgres.repository.TerminalMachineRepository;
import nika.tax.reporter.postgres.repository.v2.CardTransactionRepositoryV2;
import nika.tax.reporter.postgres.repository.v2.CustomerRepositoryV2;

@Configuration
@Slf4j
public class OracleJdbcCardTransactionJob {
	private final OracleCardTransactionRepository oracleCardTransactionRepository;
	private final CardTransactionRepositoryV2 cardTransactionRepository;
	private final TerminalMachineRepository terminalMachineRepository;
	private final CustomerRepositoryV2 customerRepository;
	@Value("${maintenace.start.date}")
	private String startDate;
	@Value("${maintenace.end.date}")
	private String endDate;
	@Value("${maintenace.mode.enabled}")
	private boolean isMaintenanceMode;
	private final ZoneId zoneId;

	public OracleJdbcCardTransactionJob(OracleCardTransactionRepository oracleCardTransactionRepository,
			CardTransactionRepositoryV2 cardTransactionRepository, ZoneId zoneId,
			TerminalMachineRepository terminalMachineRepository, CustomerRepositoryV2 customerRepository) {
		this.oracleCardTransactionRepository = oracleCardTransactionRepository;
		this.cardTransactionRepository = cardTransactionRepository;
		this.terminalMachineRepository = terminalMachineRepository;
		this.customerRepository = customerRepository;
		this.zoneId = zoneId;
	}

	@Scheduled(cron = "${cards.pull.cron.expression}")
	void readCardTransaction() {
		LocalDate date = LocalDate.now(zoneId);
		LocalDateTime start = date.atStartOfDay();
		LocalDateTime end = date.plusDays(1).atStartOfDay();
		log.info("READING CARD TRANSACTION FROM ORACLE DATABASE BETWEEN {} AND {}", start, end);
		var transactions = oracleCardTransactionRepository.findTodayTransaction(start, end);
		log.info("Found {} card transactions from Oracle database between {} and {}", transactions.size(), start, end);

		try {
			for (CardTransactionDto transaction : transactions) {
				handleCardTransactionWithMachineId(transaction);
			}

		} catch (Exception e) {
			log.error("Error reading card transactions from Oracle database", e);
		}
		log.info(
				"=======END IF READING CARD TRANSACTION FROM ORACLE DATABASE BETWEEN {} AND {} FOR CARD TRANSACTIONS:{} ",
				start, end, transactions.size());

	}

	@Scheduled(cron = "${cards.maintenance.cron.expression}")
	void readCardTransactionInMaintenanceMode() {
		log.info("READING CARD TRANSACTION FROM ORACLE DATABASE IN MAINTENANCE MODE BETWEEN {} AND {}", startDate,
				endDate);
		if (!isMaintenanceMode) {
			log.info("Maintenance mode is disabled. Skipping card transaction reading.");
			return;
		}
		var transactions = oracleCardTransactionRepository.findAllForMaintenace(startDate, endDate);
		try {
			for (CardTransactionDto transaction : transactions) {
				handleCardTransactionWithMachineId(transaction);
			}

		} catch (Exception e) {
			log.error("Error reading card transactions from Oracle database", e);
		}
		log.info(
				"========END OF READING CARD TRANSACTION FROM ORACLE DATABASE IN MAINTENANCE MODE BETWEEN {} AND {} FOR CARD TRANSACTIONS:{}",
				startDate, endDate, transactions.size());
	}

	void handleCardTransaction(CardTransactionDto transaction) {
		log.info("Handling card transaction: {}", transaction);

		terminalMachineRepository.getByPosNumber(transaction.getPosNumber())
				.ifPresentOrElse(terminalMachine -> log.info("Found terminal machine: {}", terminalMachine), () -> {
					log.warn("Terminal machine not found for posId: {},posName:{}", transaction.getPosNumber(),
							transaction.getPosName());
					terminalMachineRepository.save(transaction.toTerminalMachineEntity());
				});

		cardTransactionRepository.getByTransactionGuid(transaction.getTransactionGuid()).ifPresentOrElse(
				existingTransaction -> log.info("Card transaction already exists: {}", existingTransaction), () -> {
					var newTransaction = cardTransactionRepository.save(transaction.toCardTransactionEntity());
					log.info("Saved new card transaction: {}", newTransaction);
				});

	}

	void handleCardTransactionWithMachineId(CardTransactionDto transaction) {
		log.info("Handling card transaction: {}", transaction);
		Customer customer = customerRepository.getByClientId(transaction.getClientId()).orElseGet(() -> {
			log.warn("Customer  not found for posId: {}, posName: {}", transaction.getPosNumber(),
					transaction.getPosName());

			Customer newCustomer = transaction.toCustomerEntity();
			return customerRepository.save(newCustomer);
		});
		TerminalMachine terminalMachine = terminalMachineRepository.getByPosNumber(transaction.getPosNumber())
				.orElseGet(() -> {
					log.warn("Terminal machine not found for posId: {}, posName: {}", transaction.getPosNumber(),
							transaction.getPosName());

					TerminalMachine newTerminal = transaction.toTerminalMachineEntity();
					return terminalMachineRepository.save(newTerminal);
				});

		log.info("Using terminal machine: {}", terminalMachine);
		cardTransactionRepository.getByTransactionGuid(transaction.getTransactionGuid()).ifPresentOrElse(
				existingTransaction -> log.info("Card transaction already exists: {}", existingTransaction), () -> {
					CardTransaction newTransaction = transaction.toCardTransactionEntity();
					newTransaction.setMachine(terminalMachine); // if relationship exists
					newTransaction.setCustomer(customer); // if relationship exists
					newTransaction.setSdcId(terminalMachine.getSdcId()); // set sdcId from terminal machine
					newTransaction = cardTransactionRepository.save(newTransaction);
					log.info("Saved new card transaction: {}", newTransaction);
				});
	}
}
