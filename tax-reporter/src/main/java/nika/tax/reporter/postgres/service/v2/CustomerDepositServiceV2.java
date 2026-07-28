package nika.tax.reporter.postgres.service.v2;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import nika.tax.reporter.postgres.domain.CardTransaction;
import nika.tax.reporter.postgres.domain.CustomerDeposit;
import nika.tax.reporter.postgres.domain.DepositCardTransaction;
import nika.tax.reporter.postgres.dto.v2.CustomerDepositFormV2;
import nika.tax.reporter.postgres.filter.v2.CustomerDepositFilterV2;
import nika.tax.reporter.postgres.mapper.v2.CustomerDepositMapperV2;
import nika.tax.reporter.postgres.repository.v2.CustomerDepositRepositoryV2;
import nika.tax.reporter.postgres.repository.v2.DepositCardTransactionRepositoryV2;
import nika.tax.reporter.postgres.spec.v2.CustomerDepositSpecificationsV2;

@Service
@RequiredArgsConstructor
public class CustomerDepositServiceV2 {

	private final CustomerDepositRepositoryV2 repositoryCustomerDepositRepositoryV2;
	private final DepositCardTransactionRepositoryV2 depositCardTransactionRepositoryV2;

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

	public void allocate(CardTransaction tx) {

		BigDecimal remaining = tx.getTotalAmount();

		List<CustomerDeposit> deposits = repositoryCustomerDepositRepositoryV2
				.findByCustomerIdAndCurrentBalanceGreaterThanOrderByDateTimeTransactionAsc(tx.getCustomer().getId(),
						BigDecimal.ZERO);

		for (CustomerDeposit deposit : deposits) {

			if (remaining.compareTo(BigDecimal.ZERO) <= 0)
				break;

			BigDecimal available = deposit.getCurrentBalance();

			BigDecimal allocated = available.min(remaining);

			DepositCardTransaction allocation = DepositCardTransaction.builder().customer(tx.getCustomer())
					.deposit(deposit).transaction(tx).allocatedAmount(allocated).build();

			deposit.setCurrentBalance(available.subtract(allocated));

			remaining = remaining.subtract(allocated);

			depositCardTransactionRepositoryV2.save(allocation);

			repositoryCustomerDepositRepositoryV2.save(deposit);
		}

		if (remaining.compareTo(BigDecimal.ZERO) > 0) {
			throw new RuntimeException("Customer has insufficient deposit balance");
		}
	}
}
