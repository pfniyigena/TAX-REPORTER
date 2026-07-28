package nika.tax.reporter.postgres.service.v2;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.postgres.domain.CardTransaction;
import nika.tax.reporter.postgres.domain.CustomerDeposit;
import nika.tax.reporter.postgres.domain.DepositCardTransaction;
import nika.tax.reporter.postgres.dto.v2.CustomerDepositFormV2;
import nika.tax.reporter.postgres.filter.v2.CustomerDepositFilterV2;
import nika.tax.reporter.postgres.mapper.v2.CustomerDepositMapperV2;
import nika.tax.reporter.postgres.repository.projection.TransactionAllocationRow;
import nika.tax.reporter.postgres.repository.v2.CardTransactionRepositoryV2;
import nika.tax.reporter.postgres.repository.v2.CustomerDepositRepositoryV2;
import nika.tax.reporter.postgres.repository.v2.DepositCardTransactionRepositoryV2;
import nika.tax.reporter.postgres.spec.v2.CustomerDepositSpecificationsV2;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerDepositServiceV2 {
	private final CustomerDepositRepositoryV2 repositoryCustomerDepositRepositoryV2;
	private final DepositCardTransactionRepositoryV2 depositCardTransactionRepositoryV2;
	private final CardTransactionRepositoryV2 cardTransactionRepositoryV2;

	public Page<CustomerDeposit> search(CustomerDepositFilterV2 filter, Pageable pageable) {
		return repositoryCustomerDepositRepositoryV2.findAll(CustomerDepositSpecificationsV2.build(filter), pageable);
	}

	public CustomerDeposit getOrThrow(UUID id) {
		return repositoryCustomerDepositRepositoryV2.findById(id).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No customer deposit found with id " + id));
	}

	public CustomerDeposit create(CustomerDepositFormV2 form) {
		CustomerDeposit entity = new CustomerDeposit();
		if (form.getTransactionGuid() == null || form.getTransactionGuid().isBlank()) {
			form.setTransactionGuid(UUID.randomUUID().toString());
		}
		CustomerDepositMapperV2.applyToEntity(form, entity);
		return repositoryCustomerDepositRepositoryV2.save(entity);
	}

	public CustomerDeposit update(UUID id, CustomerDepositFormV2 form) {
		CustomerDeposit entity = getOrThrow(id);
		CustomerDepositMapperV2.applyToEntity(form, entity);
		return repositoryCustomerDepositRepositoryV2.save(entity);
	}

	/**
	 * Page-level subtotal only — see the identical note on
	 * CardTransactionService.pageSubtotal.
	 */
	public BigDecimal pageSubtotal(Page<CustomerDeposit> page) {
		return page.getContent().stream().map(CustomerDeposit::getTotalAmount).filter(Objects::nonNull)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}


/**
 * Batched replacement for calling allocateTransactionToCustomerDeposit() once per transaction
 * in a loop — same allocation rules (FIFO across available deposits, a transaction can split
 * across multiple deposits, a deposit's balance is decremented as it's consumed), but:
 *
 *   1. FIXES A REAL BUG in the original per-transaction method: if a transaction was only
 *      partially covered on a previous run (deposits ran out before it was fully allocated),
 *      re-running allocateTransactionToCustomerDeposit on it started `remaining` from
 *      cardTransaction.getTotalAmount() again — the FULL original amount, with no memory of
 *      what was already allocated last time. That creates a second, overlapping set of
 *      DepositCardTransaction records on top of the first, so the transaction ends up
 *      "allocated" for more than its actual value, and deposit balances drain faster than
 *      they should. This method bulk-fetches each transaction's already-allocated total
 *      up front (sumAllocatedAmountByTransactionForCustomer) and starts `remaining` from
 *      totalAmount MINUS that, so resuming a partially-allocated transaction on a later run
 *      continues correctly instead of double-counting.
 *
 *   2. Touches the DB a small, fixed number of times per customer instead of 2-3 times PER
 *      TRANSACTION (one save for the allocation record, one for the deposit, one for the
 *      transaction, inside the original's loop). All allocation decisions — including walking
 *      through deposits, splitting a transaction across more than one, decrementing balances —
 *      happen in memory against the loaded deposit/transaction lists; only the final,
 *      already-decided writes get saved, batched.
 *
 * Deposits and transactions are still processed in the SAME order the original relied on
 * (findAvailableDeposits' and getByCustomerAndAllocated's own ordering) — if those don't
 * already return results ordered oldest-first, FIFO correctness depends on adding that
 * ordering at the query level, same caution as everywhere else FIFO matching happens in
 * this app.
 *
 * @return how many transactions were newly fully-allocated (remaining reached zero) in this run.
 */
@Transactional
public int allocateTransactionsForCustomer(UUID customerId) {

    List<CustomerDeposit> deposits = repositoryCustomerDepositRepositoryV2
            .findAvailableDeposits(customerId, BigDecimal.ZERO);
    if (deposits.isEmpty()) {
        return 0;
    }

    List<CardTransaction> transactions = cardTransactionRepositoryV2
            .getByCustomerIdAndAllocatedOrderByDateTimeTransactionAsc(customerId, Boolean.FALSE);
    if (transactions.isEmpty()) {
        return 0;
    }

    // Bulk-fetch: how much is ALREADY allocated for each of these transactions from a prior
    // run, so a partially-covered transaction resumes correctly instead of restarting from
    // its full amount. This one query is what fixes the double-allocation bug.
    Map<UUID, BigDecimal> alreadyAllocated = depositCardTransactionRepositoryV2
            .sumAllocatedAmountByTransactionForCustomer(customerId)
            .stream()
            .collect(Collectors.toMap(
                    TransactionAllocationRow::getTransactionId,
                    TransactionAllocationRow::getAllocatedAmount));

    Iterator<CustomerDeposit> depositIterator = deposits.iterator();
    CustomerDeposit currentDeposit = depositIterator.hasNext() ? depositIterator.next() : null;

    List<DepositCardTransaction> newAllocations = new ArrayList<>();
    Set<CustomerDeposit> depositsTouched = new LinkedHashSet<>();
    List<CardTransaction> newlyCompleted = new ArrayList<>();
    int completedCount = 0;

    for (CardTransaction tx : transactions) {
        BigDecimal already = alreadyAllocated.getOrDefault(tx.getId(), BigDecimal.ZERO);
        BigDecimal remaining = tx.getTotalAmount().subtract(already);

        while (remaining.compareTo(BigDecimal.ZERO) > 0 && currentDeposit != null) {
            BigDecimal available = currentDeposit.getCurrentBalance();

            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                currentDeposit = depositIterator.hasNext() ? depositIterator.next() : null;
                continue;
            }

            BigDecimal allocate = available.min(remaining);

            newAllocations.add(DepositCardTransaction.builder()
                    .customer(tx.getCustomer())
                    .deposit(currentDeposit)
                    .transaction(tx)
                    .allocatedAmount(allocate)
                    .build());

            currentDeposit.setCurrentBalance(available.subtract(allocate));
            depositsTouched.add(currentDeposit);
            remaining = remaining.subtract(allocate);

            if (currentDeposit.getCurrentBalance().compareTo(BigDecimal.ZERO) <= 0) {
                currentDeposit = depositIterator.hasNext() ? depositIterator.next() : null;
            }
        }

        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            tx.setAllocated(Boolean.TRUE);
            newlyCompleted.add(tx);
            completedCount++;
        } else {
            log.warn("Customer {} transaction {} still short {} after available deposits exhausted — will resume from this point next run.",
                    customerId, tx.getId(), remaining);
        }

        if (currentDeposit == null) {
            break; // this customer has no deposit balance left at all — remaining transactions stay unallocated this run
        }
    }

    if (!newAllocations.isEmpty()) {
        depositCardTransactionRepositoryV2.saveAll(newAllocations);
    }
    if (!depositsTouched.isEmpty()) {
        repositoryCustomerDepositRepositoryV2.saveAll(depositsTouched);
    }
    if (!newlyCompleted.isEmpty()) {
        cardTransactionRepositoryV2.saveAll(newlyCompleted);
    }

    return completedCount;
}
}
