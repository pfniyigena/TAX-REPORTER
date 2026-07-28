package nika.tax.reporter.postgres.job;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.postgres.repository.v2.CustomerRepositoryV2;
import nika.tax.reporter.postgres.repository.v2.StampMachineRepositoryV2;
import nika.tax.reporter.postgres.service.v2.CardTransactionServiceV2;
import nika.tax.reporter.postgres.service.v2.CustomerDepositServiceV2;

@Component
@Slf4j
public class PostgresJob {

	private static final int MATCHING_PARALLELISM = 8; // tune against Hikari pool size

	@Value("${matching.mode.enabled}")
	private boolean isMatchingMode;
	private final StampMachineRepositoryV2 stampMachineRepositoryV2;
	private final CardTransactionServiceV2 cardTransactionServiceV2;
	private final CustomerRepositoryV2 customerRepositoryV2;
	private final CustomerDepositServiceV2 customerDepositServiceV2;

	public PostgresJob(StampMachineRepositoryV2 stampMachineRepositoryV2,
			CardTransactionServiceV2 cardTransactionServiceV2, CustomerRepositoryV2 customerRepositoryV2, CustomerDepositServiceV2 customerDepositServiceV2) {
		this.stampMachineRepositoryV2 = stampMachineRepositoryV2;
		this.cardTransactionServiceV2 = cardTransactionServiceV2;
		this.customerRepositoryV2 = customerRepositoryV2;
		this.customerDepositServiceV2 = customerDepositServiceV2;
	}

	@Scheduled(cron = "${matching.mode.cron.expression}")
	void matchingCardWithInvoices() {
		var reset = cardTransactionServiceV2.resetProcessedTransactions();
		log.info("Reset {} processed transactions to unprocessed.", reset);
		if (!isMatchingMode) {
			log.debug("Matching mode is disabled. Skipping this run.");
			return;
		}

		List<String> sdcIds = stampMachineRepositoryV2.findAllEnabledSdcIds();
		log.info("Matching run starting: {} enabled stamp machines.", sdcIds.size());

		AtomicInteger failures = new AtomicInteger();
		ForkJoinPool pool = new ForkJoinPool(MATCHING_PARALLELISM);
		try {
			pool.submit(() -> sdcIds.parallelStream().forEach(sdcId -> {
				try {
					cardTransactionServiceV2.matchAndProcessTransactions(sdcId);
					log.info("===================Matching completed for SDC {}", sdcId);
				} catch (Exception e) {
					failures.incrementAndGet();
					log.error("Matching failed for SDC {}", sdcId, e);
				}
			})).get();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			log.error("Matching run interrupted", e);
		} catch (ExecutionException e) {
			log.error("Matching run failed unexpectedly", e.getCause());
		} finally {
			pool.shutdown();
		}

		log.info("Matching run complete: {} machines processed, {} failures.", sdcIds.size(), failures.get());
	}

	
}
