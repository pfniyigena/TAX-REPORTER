package nika.tax.reporter.postgres.filter.v2;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CardTransactionFilterV2 {
    private String q;
    private String status; // PROCESSED | FAILED | PENDING | null (all)
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private List<UUID> machineIds;
    private List<UUID> customerIds;
}
