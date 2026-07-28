package nika.tax.reporter.postgres.job;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.postgres.service.v2.CustomerDepositServiceV2;
import nika.tax.reporter.postgres.repository.v2.CustomerRepositoryV2;

/**
 * Orchestrates allocateCardTransactions() — paginates customers, runs them in parallel, guards
 * against overlapping runs. Deliberately does NOT contain any allocation logic itself anymore;
 * that now lives in CustomerDepositServiceV2.allocateTransactionsForCustomer(UUID), which fixes
 * a real double-allocation bug the original per-transaction method had (see that method's
 * javadoc) and does the actual DB-touching work in a small, fixed number of batched calls per
 * customer instead of 2-3 per transaction. This class's only job is deciding WHICH customers
 * to process and HOW MANY AT ONCE, not HOW to allocate.
 *
 * - Customers are paged (findIdsByAllocated below) — never loaded as one giant in-memory list,
 *   which the original getByAllocated(Boolean.TRUE) did.
 * - Customers within a page are processed in parallel via a bounded ForkJoinPool, same pattern
 *   as matchingCardWithInvoices(). Check ALLOCATION_PARALLELISM against your Hikari pool's
 *   maximum-pool-size — this claims one connection per concurrent customer being processed,
 *   on top of whatever the rest of the app needs at the same time.
 * - AtomicBoolean reentrancy guard, same as matchingCardWithInvoices() and for the same
 *   reason — this method is reachable from both the cron trigger and the manual "Run Now"
 *   button on the Jobs page, so an explicit guard matters more than it would scheduled-only.
 *
 * NEW repository method needed — see CustomerRepositoryV2.findIdsByAllocated below the class:
 * a paginated ID projection replacing getByAllocated(Boolean), which returns every matching
 * Customer at once regardless of how many millions that is.
 */
@Component
@Slf4j
public class DepositAllocationJob {

    private static final int ALLOCATION_PARALLELISM = 8; // tune against Hikari pool size
    private static final int CUSTOMER_PAGE_SIZE = 500;

    private final CustomerRepositoryV2 customerRepositoryV2;
    private final CustomerDepositServiceV2 customerDepositServiceV2;

    private final AtomicBoolean running = new AtomicBoolean(false);

    public DepositAllocationJob(CustomerRepositoryV2 customerRepositoryV2,
            CustomerDepositServiceV2 customerDepositServiceV2) {
        this.customerRepositoryV2 = customerRepositoryV2;
        this.customerDepositServiceV2 = customerDepositServiceV2;
    }

    @Scheduled(cron = "${allocate.cron.expression}")
    public void allocateCardTransactions() {
        if (!running.compareAndSet(false, true)) {
            log.warn("Allocation run requested, but a previous run is still in progress — skipping this trigger.");
            return;
        }
        try {
            runAllocation();
        } finally {
            running.set(false);
        }
    }

    /**
     * Entry point for the manual "Run Now" button on the Jobs page — same guard, same logic,
     * same code path as the scheduled trigger.
     *
     * @return true if the run actually started, false if a previous run was still in progress.
     */
    public boolean runNow() {
        if (!running.compareAndSet(false, true)) {
            return false;
        }
        try {
            runAllocation();
        } finally {
            running.set(false);
        }
        return true;
    }

    public boolean isRunning() {
        return running.get();
    }

    private void runAllocation() {
        AtomicInteger totalAllocated = new AtomicInteger();
        AtomicInteger customersProcessed = new AtomicInteger();
        AtomicInteger failures = new AtomicInteger();

        int page = 0;
        Page<UUID> customerIdsPage;

        do {
            customerIdsPage = customerRepositoryV2.findIdsByAllocated(Boolean.TRUE, PageRequest.of(page, CUSTOMER_PAGE_SIZE));
            List<UUID> customerIds = customerIdsPage.getContent();

            if (!customerIds.isEmpty()) {
                ForkJoinPool pool = new ForkJoinPool(ALLOCATION_PARALLELISM);
                try {
                    pool.submit(() -> customerIds.parallelStream().forEach(customerId -> {
                        try {
                            int completed = customerDepositServiceV2.allocateTransactionsForCustomer(customerId);
                            if (completed > 0) {
                                totalAllocated.addAndGet(completed);
                                customersProcessed.incrementAndGet();
                            }
                        } catch (Exception e) {
                            failures.incrementAndGet();
                            log.error("Allocation failed for customer {}", customerId, e);
                        }
                    })).get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.error("Allocation run interrupted", e);
                    pool.shutdown();
                    break;
                } catch (ExecutionException e) {
                    log.error("Allocation run failed unexpectedly", e.getCause());
                } finally {
                    pool.shutdown();
                }
            }

            page++;
        } while (customerIdsPage.hasNext());

        log.info("Allocation run complete: {} transactions fully allocated across {} customers, {} failures.",
                totalAllocated.get(), customersProcessed.get(), failures.get());
    }
}
