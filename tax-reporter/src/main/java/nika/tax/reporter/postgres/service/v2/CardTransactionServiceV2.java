package nika.tax.reporter.postgres.service.v2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.postgres.domain.CardTransaction;
import nika.tax.reporter.postgres.domain.TaxReporterInvoice;
import nika.tax.reporter.postgres.dto.v2.CardTransactionFormV2;
import nika.tax.reporter.postgres.filter.v2.CardTransactionFilterV2;
import nika.tax.reporter.postgres.mapper.v2.CardTransactionMapperV2;
import nika.tax.reporter.postgres.repository.TaxReporterInvoiceRepository;
import nika.tax.reporter.postgres.repository.v2.CardTransactionRepositoryV2;
import nika.tax.reporter.postgres.spec.v2.CardTransactionSpecificationsV2;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardTransactionServiceV2 {

	private final CardTransactionRepositoryV2 cardTransactionRepository;
	private final TaxReporterInvoiceRepository taxReporterInvoiceRepository;

	public Page<CardTransaction> search(CardTransactionFilterV2 filter, Pageable pageable) {
		return cardTransactionRepository.findAll(CardTransactionSpecificationsV2.build(filter), pageable);
	}

	public CardTransaction getOrThrow(UUID id) {
		return cardTransactionRepository.findById(id).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No transaction found with id " + id));
	}

	public CardTransaction create(CardTransactionFormV2 form) {
		CardTransaction entity = new CardTransaction();
		if (form.getTransactionGuid() == null || form.getTransactionGuid().isBlank()) {
			form.setTransactionGuid(UUID.randomUUID().toString());
		}
		CardTransactionMapperV2.applyToEntity(form, entity);
		return cardTransactionRepository.save(entity);
	}

	public CardTransaction update(UUID id, CardTransactionFormV2 form) {
		CardTransaction entity = getOrThrow(id);
		CardTransactionMapperV2.applyToEntity(form, entity);
		return cardTransactionRepository.save(entity);
	}

	/**
	 * Sums totalAmount for whatever page of results is currently displayed. NOTE:
	 * this is a page-level subtotal only (cheap, no extra query) — it is NOT a
	 * grand total across all matching rows, which would need a separate aggregate
	 * query (see CardTransactionRepository if you want to add one
	 * with @Query("select sum(t.totalAmount) from CardTransaction t where ...")).
	 */
	public BigDecimal pageSubtotal(Page<CardTransaction> page) {
		return page.getContent().stream().map(CardTransaction::getTotalAmount).filter(Objects::nonNull)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	public void matchAndProcessTransactions(String sdcId) {

		var unprocessedTransactions = cardTransactionRepository
				.getBySdcIdAndProcessedOrderByDateTimeTransactionAsc(sdcId, Boolean.FALSE);
		for (CardTransaction transaction : unprocessedTransactions) {
			String stampData = processTransaction(transaction);
			if (stampData != null) {
				transaction.setStampData(stampData);
				transaction.setSuccess(Boolean.TRUE);
			}
			transaction.setProcessed(true);
			cardTransactionRepository.save(transaction);
		}
	}

	public void matchAndProcessTransactionsStep2(String sdcId) {

		var unprocessedTransactions = cardTransactionRepository
				.getBySdcIdAndProcessedOrderByDateTimeTransactionAsc(sdcId, Boolean.FALSE);
		for (CardTransaction transaction : unprocessedTransactions) {
			String stampData = processTransactionStep2(transaction);
			if (stampData != null) {
				transaction.setStampData(stampData);
				transaction.setSuccess(Boolean.TRUE);
			}
			transaction.setProcessed(true);
			cardTransactionRepository.save(transaction);
		}
	}

	public void matchAndProcessTransactionsStep3(String sdcId) {

		var unprocessedTransactions = cardTransactionRepository
				.getBySdcIdAndProcessedOrderByDateTimeTransactionAsc(sdcId, Boolean.FALSE);
		for (CardTransaction transaction : unprocessedTransactions) {
			String stampData = processTransactionStep3(transaction);
			if (stampData != null) {
				transaction.setStampData(stampData);
				transaction.setSuccess(Boolean.TRUE);
			}
			transaction.setProcessed(true);
			cardTransactionRepository.save(transaction);
		}
	}

	private String processTransaction(CardTransaction transaction) {
		var matchingInvoices = taxReporterInvoiceRepository
				.findBySdcIdAndPaymentModeContainingIgnoreCaseAndProcessedOrderByStampDateAsc(transaction.getSdcId(),
						"CARD", Boolean.FALSE);
		for (TaxReporterInvoice invoice : matchingInvoices) {
			LocalDateTime transactionDate = transaction.getDateTimeTransaction();
			LocalDateTime invoiceDate = invoice.getStampDate();
			BigDecimal transactionAmount = transaction.getTotalAmount();
			BigDecimal invoiceAmount = invoice.getPaidAmount();

			if (transactionDate.toLocalDate().equals(invoiceDate.toLocalDate())
					&& transactionAmount.compareTo(invoiceAmount) == 0) {
				log.info("Matched transaction {} with invoice {} bAased on amount and date", transaction.getId(),
						invoice.getId());
				invoice.setProcessed(Boolean.TRUE);
				taxReporterInvoiceRepository.save(invoice);
				return invoice.getStampData();
			} else if (transactionAmount.compareTo(invoiceAmount) == 0) {
				log.info("Matched transaction {} with invoice {} based on amount only", transaction.getId(),
						invoice.getId());
				invoice.setProcessed(Boolean.TRUE);
				taxReporterInvoiceRepository.save(invoice);
				return invoice.getStampData();
			}

			else if (transactionAmount.toBigInteger().compareTo(invoiceAmount.toBigInteger()) == 0) {
				log.info("Matched transaction {} with invoice {} based on amount only", transaction.getId(),
						invoice.getId());
				invoice.setProcessed(Boolean.TRUE);
				taxReporterInvoiceRepository.save(invoice);
				return invoice.getStampData();
			}
			else if (transactionAmount.setScale(0, RoundingMode.DOWN).compareTo(invoiceAmount.setScale(0, RoundingMode.DOWN)) == 0) {
				log.info("Matched transaction {} with invoice {} based on amount only", transaction.getId(),
						invoice.getId());
				invoice.setProcessed(Boolean.TRUE);
				taxReporterInvoiceRepository.save(invoice);
				return invoice.getStampData();
			}
			else if (transactionAmount.setScale(0, RoundingMode.HALF_UP).compareTo(invoiceAmount.setScale(0, RoundingMode.HALF_UP)) == 0) {
				log.info("Matched transaction {} with invoice {} based on amount only", transaction.getId(),
						invoice.getId());
				invoice.setProcessed(Boolean.TRUE);
				taxReporterInvoiceRepository.save(invoice);
				return invoice.getStampData();
			}
			else {
				log.info("No match for transaction {} with invoice {}", transaction.getId(), invoice.getId());

			}

		}
		return null;
	}

	public String processTransactionStep2(CardTransaction transaction) {
		var matchingInvoices = taxReporterInvoiceRepository
				.findBySdcIdAndPaymentModeContainingIgnoreCaseAndProcessedOrderByStampDateAsc(transaction.getSdcId(),
						"CARD", Boolean.FALSE);
		for (TaxReporterInvoice invoice : matchingInvoices) {
			BigDecimal transactionAmount = transaction.getTotalAmount();
			BigDecimal invoiceAmount = invoice.getPaidAmount();

			if (transactionAmount.compareTo(invoiceAmount) == 0) {
				log.info("Matched transaction {} with invoice {}", transaction.getId(), invoice.getId());
				invoice.setProcessed(Boolean.TRUE);
				taxReporterInvoiceRepository.save(invoice);
				return invoice.getStampData();
			} else {
				log.info("No match for transaction {} with invoice {}", transaction.getId(), invoice.getId());

			}

		}
		return null;
	}

	private String processTransactionStep3(CardTransaction transaction) {
		var matchingInvoices = taxReporterInvoiceRepository
				.findBySdcIdAndPaymentModeContainingIgnoreCaseAndProcessedOrderByStampDateAsc(transaction.getSdcId(),
						"CARD", Boolean.FALSE);
		for (TaxReporterInvoice invoice : matchingInvoices) {
			LocalDateTime transactionDate = transaction.getDateTimeTransaction();
			LocalDateTime invoiceDate = invoice.getStampDate();

			if (transactionDate.toLocalDate().equals(invoiceDate.toLocalDate())) {
				log.info("Matched transaction {} with invoice {}", transaction.getId(), invoice.getId());
				invoice.setProcessed(Boolean.TRUE);
				taxReporterInvoiceRepository.save(invoice);
				return invoice.getStampData();
			} else {
				log.info("No match for transaction {} with invoice {}", transaction.getId(), invoice.getId());

			}

		}
		return null;
	}

	public String processTransactionV2(CardTransaction transaction) {
		String result = null;
		var matchingInvoices = taxReporterInvoiceRepository
				.findBySdcIdAndPaymentModeContainingIgnoreCase(transaction.getSdcId(), "CARD");
		for (TaxReporterInvoice invoice : matchingInvoices) {
			LocalDateTime transactionDate = transaction.getDateTimeTransaction();
			LocalDateTime invoiceDate = invoice.getStampDate();
			BigDecimal transactionAmount = transaction.getTotalAmount();
			BigDecimal invoiceAmount = invoice.getPaidAmount();
			boolean dateMatches = transactionDate.toLocalDate().equals(invoiceDate.toLocalDate());
			boolean amountMatches = transactionAmount.compareTo(invoiceAmount) == 0;

			log.debug("Date match: {}, Transaction date: {}, Invoice date: {}", dateMatches,
					transactionDate.toLocalDate(), invoiceDate.toLocalDate());

			log.debug("Amount match: {}, Transaction amount: {}, Invoice amount: {}", amountMatches, transactionAmount,
					invoiceAmount);
			String dateLog = String.format("Date match: %s, Transaction date: %s, Invoice date: %s", dateMatches,
					transactionDate.toLocalDate(), invoiceDate.toLocalDate());

			String amountLog = String.format("Amount match: %s, Transaction amount: %s, Invoice amount: %s",
					amountMatches, transactionAmount, invoiceAmount);

			if (dateMatches && amountMatches) {
				log.info("Matched transaction {} with invoice {}", transaction.getId(), invoice.getId());

				result = invoice.getStampData();

			} else {
				log.info("No match for transaction {} with invoice {}", transaction.getId(), invoice.getId());
				invoice.setFailureReason(dateLog + "|" + amountLog);
			}
			invoice.setProcessed(Boolean.TRUE);
			taxReporterInvoiceRepository.save(invoice);
		}
		return result;
	}
}
