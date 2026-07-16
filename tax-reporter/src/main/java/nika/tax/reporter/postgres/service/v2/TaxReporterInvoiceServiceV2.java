package nika.tax.reporter.postgres.service.v2;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import nika.tax.reporter.postgres.domain.TaxReporterInvoice;
import nika.tax.reporter.postgres.dto.v2.TaxReporterInvoiceFormV2;
import nika.tax.reporter.postgres.exception.v2.DuplicateValueException;
import nika.tax.reporter.postgres.filter.v2.TaxReporterInvoiceFilterV2;
import nika.tax.reporter.postgres.mapper.v2.TaxReporterInvoiceMapperV2;
import nika.tax.reporter.postgres.repository.v2.TaxReporterInvoiceRepositoryV2;
import nika.tax.reporter.postgres.spec.v2.TaxReporterInvoiceSpecificationsV2;


@Service
@RequiredArgsConstructor
public class TaxReporterInvoiceServiceV2 {

    private final TaxReporterInvoiceRepositoryV2 repository;

    public Page<TaxReporterInvoice> search(TaxReporterInvoiceFilterV2 filter, Pageable pageable) {
        return repository.findAll(TaxReporterInvoiceSpecificationsV2.build(filter), pageable);
    }

    public TaxReporterInvoice getOrThrow(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No invoice found with id " + id));
    }

    public TaxReporterInvoice create(TaxReporterInvoiceFormV2 form) {
        TaxReporterInvoice entity = new TaxReporterInvoice();
        TaxReporterInvoiceMapperV2.applyToEntity(form, entity);
        return saveOrThrowDuplicate(entity);
    }

    public TaxReporterInvoice update(UUID id, TaxReporterInvoiceFormV2 form) {
        TaxReporterInvoice entity = getOrThrow(id);
        TaxReporterInvoiceMapperV2.applyToEntity(form, entity);
        return saveOrThrowDuplicate(entity);
    }

    /**
     * Sums totalAmount for whatever page of results is currently displayed —
     * a page-level subtotal only, same caveat as CardTransactionService.
     */
    public BigDecimal pageSubtotal(Page<TaxReporterInvoice> page) {
        return page.getContent().stream()
                .map(TaxReporterInvoice::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private TaxReporterInvoice saveOrThrowDuplicate(TaxReporterInvoice entity) {
        try {
            return repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateValueException(
                    "An invoice with this stamp data already exists (stamp_data is unique).");
        }
    }
}
