package nika.tax.reporter.postgres.service.v2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.postgres.domain.CardTransaction;
import nika.tax.reporter.postgres.domain.TaxReporterInvoice;
import nika.tax.reporter.postgres.domain.v2.Customer;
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

	private final CardTransactionRepositoryV2 cardTransactionRepositoryV2;
	private final TaxReporterInvoiceRepository taxReporterInvoiceRepository;
	@Value("${matching.back.days}")
	private int backDays;
	public Page<CardTransaction> search(CardTransactionFilterV2 filter, Pageable pageable) {
		return cardTransactionRepositoryV2.findAll(CardTransactionSpecificationsV2.build(filter), pageable);
	}

	public CardTransaction getOrThrow(UUID id) {
		return cardTransactionRepositoryV2.findById(id).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No transaction found with id " + id));
	}

	public CardTransaction create(CardTransactionFormV2 form) {
		CardTransaction entity = new CardTransaction();
		if (form.getTransactionGuid() == null || form.getTransactionGuid().isBlank()) {
			form.setTransactionGuid(UUID.randomUUID().toString());
		}
		CardTransactionMapperV2.applyToEntity(form, entity);
		return cardTransactionRepositoryV2.save(entity);
	}

	public CardTransaction update(UUID id, CardTransactionFormV2 form) {
		CardTransaction entity = getOrThrow(id);
		CardTransactionMapperV2.applyToEntity(form, entity);
		return cardTransactionRepositoryV2.save(entity);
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

	/**
	 * Manual one-click "process this transaction" action from the detail view — a
	 * shortcut for what's already possible via the edit form's Processed/Success
	 * checkboxes, not a new capability. Marks the transaction both processed and
	 * successful: a human confirming "this is fine" via this button is a distinct
	 * action from the automated matching engine, which can also mark a transaction
	 * processed-but-failed; this manual path only ever represents a successful
	 * outcome, since a "manually mark this as failed" action isn't what this button
	 * is for — that's still an edit-form change, not a one-click action.
	 */
	public CardTransaction markProcessed(UUID id) {
		CardTransaction transaction = getOrThrow(id);
		String stampData = processTransaction(transaction);
		if (stampData != null) {
			transaction.setStampData(stampData);
			transaction.setSuccess(Boolean.TRUE);
		}
		transaction.setProcessed(true);
		cardTransactionRepositoryV2.save(transaction);
		return transaction;
	}

	public void matchAndProcessTransactions(String sdcId) {

		var unprocessedTransactions = cardTransactionRepositoryV2
				.getBySdcIdAndProcessedOrderByDateTimeTransactionAsc(sdcId, Boolean.FALSE);
		for (CardTransaction transaction : unprocessedTransactions) {
			String stampData = processTransaction(transaction);
			if (stampData != null) {
				transaction.setStampData(stampData);
				transaction.setSuccess(Boolean.TRUE);
			}
			transaction.setProcessed(true);
			cardTransactionRepositoryV2.save(transaction);
		}
	}

	private String processTransaction(CardTransaction transaction) {
		var matchingInvoices = taxReporterInvoiceRepository
				.findBySdcIdAndPaymentModeContainingIgnoreCaseAndProcessedOrderByStampDateAsc(transaction.getSdcId(),
						"CARD", Boolean.FALSE);
		for (TaxReporterInvoice invoice : matchingInvoices) {
			LocalDateTime transactionDate = transaction.getDateTimeTransaction();
			LocalDateTime invoiceDate = invoice.getStampDate();
			LocalDateTime invoiceDatePlusOne = invoice.getStampDate().minusDays(backDays);
			BigDecimal transactionAmount = transaction.getTotalAmount();
			BigDecimal transactionAmount2 = transaction.getQuantity().multiply(transaction.getUnitPrice());
			BigDecimal invoiceAmount = invoice.getPaidAmount();

			if (transactionDate.toLocalDate().equals(invoiceDate.toLocalDate())) {

				if ((transactionAmount.compareTo(invoiceAmount) == 0)
						|| (transactionAmount2.compareTo(invoiceAmount) == 0)
						|| (transactionAmount.toBigInteger().compareTo(invoiceAmount.toBigInteger()) == 0)
						|| (transactionAmount2.toBigInteger().compareTo(invoiceAmount.toBigInteger()) == 0)
						|| (transactionAmount.setScale(0, RoundingMode.DOWN)
								.compareTo(invoiceAmount.setScale(0, RoundingMode.DOWN)) == 0)
						|| (transactionAmount2.setScale(0, RoundingMode.DOWN)
								.compareTo(invoiceAmount.setScale(0, RoundingMode.DOWN)) == 0)
						|| (transactionAmount.setScale(0, RoundingMode.HALF_UP)
								.compareTo(invoiceAmount.setScale(0, RoundingMode.HALF_UP)) == 0)
						|| (transactionAmount2.setScale(0, RoundingMode.HALF_UP)
								.compareTo(invoiceAmount.setScale(0, RoundingMode.HALF_UP)) == 0)
						|| isWithinMagnitude(transactionAmount, invoiceAmount)) {
					log.info(
							"Matched transaction {} with invoice {} on transaction amount:{} on date:{} based on amount and date",
							transaction.getId(), invoice.getId(), transaction.getTotalAmount(),
							transaction.getDateTimeTransaction());
					invoice.setProcessed(Boolean.TRUE);
					taxReporterInvoiceRepository.save(invoice);
					return invoice.getStampData();
				}

			}
			else if (transactionDate.toLocalDate().equals(invoiceDatePlusOne.toLocalDate())) {

				if ((transactionAmount.compareTo(invoiceAmount) == 0)
						|| (transactionAmount2.compareTo(invoiceAmount) == 0)
						|| (transactionAmount.toBigInteger().compareTo(invoiceAmount.toBigInteger()) == 0)
						|| (transactionAmount2.toBigInteger().compareTo(invoiceAmount.toBigInteger()) == 0)
						|| (transactionAmount.setScale(0, RoundingMode.DOWN)
								.compareTo(invoiceAmount.setScale(0, RoundingMode.DOWN)) == 0)
						|| (transactionAmount2.setScale(0, RoundingMode.DOWN)
								.compareTo(invoiceAmount.setScale(0, RoundingMode.DOWN)) == 0)
						|| (transactionAmount.setScale(0, RoundingMode.HALF_UP)
								.compareTo(invoiceAmount.setScale(0, RoundingMode.HALF_UP)) == 0)
						|| (transactionAmount2.setScale(0, RoundingMode.HALF_UP)
								.compareTo(invoiceAmount.setScale(0, RoundingMode.HALF_UP)) == 0)
						|| isWithinMagnitude(transactionAmount, invoiceAmount)) {
					log.info(
							"Matched transaction {} with invoice {} on transaction amount:{} on date:{} based on amount and date",
							transaction.getId(), invoice.getId(), transaction.getTotalAmount(),
							transaction.getDateTimeTransaction());
					invoice.setProcessed(Boolean.TRUE);
					taxReporterInvoiceRepository.save(invoice);
					return invoice.getStampData();
				}

			}

			else {
				log.info(
						"No match for transaction {} with invoice {} on transaction amount:{} on date:{} of SDC ID:{}, Station:{}Go to processTransactionAny for further matching",
						transaction.getId(), invoice.getId(), transaction.getTotalAmount(),
						transaction.getDateTimeTransaction(), transaction.getSdcId(), transaction.getPosName());

			}

		}
		return null;
	}

	public int resetProcessedTransactions() {

		return cardTransactionRepositoryV2.resetProcessedTransactions();
	}

	private boolean isWithinMagnitude(BigDecimal a, BigDecimal b) {
		BigDecimal difference = a.subtract(b).abs();
		BigDecimal smaller = a.min(b).abs();

		int differenceDigits = difference.stripTrailingZeros().precision() - difference.stripTrailingZeros().scale();

		int smallerDigits = smaller.stripTrailingZeros().precision() - smaller.stripTrailingZeros().scale();

		return differenceDigits < smallerDigits;
	}



}
