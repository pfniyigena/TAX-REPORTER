package nika.tax.reporter.postgres.repository.projection;

import java.math.BigDecimal;
import java.util.UUID;

/** Projection for the new aggregate query below — JavaBean getter style for broad Spring
 * Data version compatibility. Put this as a nested interface inside
 * DepositCardTransactionRepositoryV2, or top-level in the same package — either works. */
public interface TransactionAllocationRow {
    UUID getTransactionId();
    BigDecimal getAllocatedAmount();
}