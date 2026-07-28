package nika.tax.reporter.postgres.domain;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "card_information")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CardInformation extends AbstractEntity {
	private static final long serialVersionUID = 1L;
	@Column(name = "card_number", nullable = true)
	private String cardNumber;
	@Column(name = "current_balance")
	private BigDecimal currentBalance;
	@ManyToOne
	@JoinColumn(name = "customer_id")
	private Customer customer;
	
}
