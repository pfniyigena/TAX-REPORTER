package nika.tax.reporter.oracle.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.oracle.repository.OracleCardTransactionRepository;

@Configuration
@Slf4j
public class OracleJdbcJob {
	private final OracleCardTransactionRepository oracleCardTransactionRepository;

	public OracleJdbcJob(OracleCardTransactionRepository oracleCardTransactionRepository) {
		this.oracleCardTransactionRepository = oracleCardTransactionRepository;
	}

	@Scheduled(fixedDelay = 120000)
	void readCardTransaction() {
		log.info("READING CARD TRANSACTION FROM ORACLE DATABASE");

		try {
			for (var transaction : oracleCardTransactionRepository.findAll()) {
				log.info("READING CARD TRANSACTION FROM ORACLE DATABASE----{}", transaction);
			}

		} catch (Exception e) {
			log.error("Error reading card transactions from Oracle database", e);
		}

	}

}
