package nika.tax.reporter.postgres.repository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import nika.tax.reporter.postgres.domain.TaxReporterInvoice;

public interface TaxReporterInvoiceRepository extends JpaRepository<TaxReporterInvoice, UUID> {
	@Query("SELECT e FROM TaxReporterInvoice e")
	Stream<TaxReporterInvoice> streamAll();

	Page<TaxReporterInvoice> findAll(Pageable pageable);

	TaxReporterInvoice getByStampData(String stampData);

	@Query("SELECT e FROM TaxReporterInvoice e  WHERE EXTRACT(YEAR FROM e.stampDate) =:year AND EXTRACT(MONTH FROM e.stampDate) =:month  AND e.transactionType=:transactionType")
	Stream<TaxReporterInvoice> monthlyReport(@Param("year") int year, @Param("month") int month,
			@Param("transactionType") String transactionType);

	@Query("SELECT e FROM TaxReporterInvoice e  WHERE EXTRACT(YEAR FROM e.stampDate) =:year AND EXTRACT(MONTH FROM e.stampDate) =:month  AND e.transactionType=:transactionType AND e.sdcId=:sdcId")
	Stream<TaxReporterInvoice> monthlyReportBySdcId(@Param("year") int year, @Param("month") int month,
			@Param("transactionType") String transactionType, @Param("sdcId") String sdcId);

	long countByRegisteredTin(String registeredTin);

	long countBySdcId(String sdcId);

	List<TaxReporterInvoice> findBySdcIdAndPaymentMode(String sdcId, String paymentMode);

	List<TaxReporterInvoice> findBySdcIdAndPaymentModeContainingIgnoreCase(String sdcId, String paymentMode);

	List<TaxReporterInvoice> findBySdcIdAndPaymentModeContainingIgnoreCaseAndProcessed(String sdcId, String paymentMode,
			Boolean processed);

	List<TaxReporterInvoice> findBySdcIdAndPaymentModeContainingIgnoreCaseAndProcessedOrderByStampDateAsc(String sdcId,
			String paymentMode, Boolean processed);

	List<TaxReporterInvoice> findBySdcIdAndProcessedOrderByStampDateAsc(String sdcId,Boolean processed);

}