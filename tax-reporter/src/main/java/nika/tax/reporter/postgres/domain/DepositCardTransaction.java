package nika.tax.reporter.postgres.domain;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import nika.tax.reporter.postgres.domain.v2.Customer;

@Data
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@Entity
@Table(name = "deposit_card_transaction")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DepositCardTransaction extends AbstractEntity {
	private static final long serialVersionUID = 1L;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "deposit_id", nullable = false)
	private CustomerDeposit deposit;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "card_transaction_id", nullable = false)
	private CardTransaction transaction;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@Column(name = "allocated_amount")
	private BigDecimal allocatedAmount;

}
