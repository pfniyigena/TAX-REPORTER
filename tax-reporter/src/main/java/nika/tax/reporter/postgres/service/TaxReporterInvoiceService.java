package nika.tax.reporter.postgres.service;

import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.api.model.InvoiceDto;
import nika.tax.reporter.postgres.domain.Institution;
import nika.tax.reporter.postgres.domain.StampMachine;
import nika.tax.reporter.postgres.domain.TaxReporterInvoice;
import nika.tax.reporter.postgres.repository.InstitutionRepository;
import nika.tax.reporter.postgres.repository.StampMachineRepository;
import nika.tax.reporter.postgres.repository.TaxReporterInvoiceRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Stream;

@Service
@Slf4j
public class TaxReporterInvoiceService {

	private final TaxReporterInvoiceRepository taxReporterInvoiceRepository;
	private final InstitutionRepository institutionRepository;
	private final StampMachineRepository stampMachineRepository;

	public TaxReporterInvoiceService(TaxReporterInvoiceRepository taxReporterInvoiceRepository,
			InstitutionRepository institutionRepository, StampMachineRepository stampMachineRepository) {
		this.taxReporterInvoiceRepository = taxReporterInvoiceRepository;
		this.institutionRepository = institutionRepository;
		this.stampMachineRepository = stampMachineRepository;
	}

	public TaxReporterInvoice createInvoice(InvoiceDto invoiceDto) {
		try {
			if (invoiceDto == null)
				return null;

			validStampMachine(invoiceDto.getRegisteredName(), invoiceDto.getRegisteredTin(), invoiceDto.getSdcId());
			TaxReporterInvoice exist = taxReporterInvoiceRepository.getByStampData(invoiceDto.getStampData());
			if (exist == null) {
				TaxReporterInvoice invoice = toInvoice(invoiceDto);
				return taxReporterInvoiceRepository.save(invoice);

			} else {
				return exist;
			}
		} catch (Exception e) {
			log.error("createInvoice:{}", e.getMessage(), e);
			return null;
		}

	}

	public boolean createInvoices(List<InvoiceDto> invoiceDto) {

		for (InvoiceDto invoice : invoiceDto) {
			validStampMachine(invoice.getRegisteredName(), invoice.getRegisteredTin(), invoice.getSdcId());
			TaxReporterInvoice exist = taxReporterInvoiceRepository.getByStampData(invoice.getStampData());
			if (exist == null) {
				TaxReporterInvoice newInvoice = toInvoice(invoice);
				taxReporterInvoiceRepository.save(newInvoice);

			} else {
				log.info("Invoice already exists with stamp data: {}", invoice.getStampData());
			}
		}
		return true;

	}

	private Institution validInstitution(String name, String tinNumber) {
		try {
			Institution institution = null;
			if (tinNumber != null && !tinNumber.isEmpty() && !tinNumber.isBlank()) {
				institution = institutionRepository.getByTinNumber(tinNumber);
				if (institution == null) {
					institution = institutionRepository
							.save(Institution.builder().name(name).tinNumber(tinNumber).enabled(Boolean.TRUE).build());
				}

			}
			return institution;
		} catch (Exception e) {
			log.error(e.getMessage());
			return null;
		}
	}

	private void validStampMachine(String name, String tinNumber, String sdcId) {
		try {
			Institution institution = validInstitution(name, tinNumber);
			if (institution != null && sdcId != null && !sdcId.isEmpty() && !sdcId.isEmpty()) {
				if (stampMachineRepository.getBySdcId(sdcId) == null) {
					stampMachineRepository.save(
							StampMachine.builder().institution(institution).sdcId(sdcId).enabled(Boolean.TRUE).build());

				}
			}

		} catch (Exception e) {
			log.error(e.getMessage());
		}
	}

	@Transactional
	public Stream<TaxReporterInvoice> streamAll() {

		return taxReporterInvoiceRepository.streamAll();
	}

	@Transactional
	public Stream<TaxReporterInvoice> monthlyReport(String sdcId, int year, int month, String transactionType) {

		if (sdcId != null && !sdcId.isEmpty() && sdcId.equals("all")) {
			return taxReporterInvoiceRepository.monthlyReport(year, month, transactionType);
		} else {
			return taxReporterInvoiceRepository.monthlyReportBySdcId(year, month, transactionType, sdcId);
		}

	}

	@Transactional
	public Page<TaxReporterInvoice> findAll(Pageable pageable) {

		return taxReporterInvoiceRepository.findAll(pageable);
	}

	private TaxReporterInvoice toInvoice(InvoiceDto invoiceDto) {

		TaxReporterInvoice invoice = new TaxReporterInvoice();
		invoice.setRegisteredName(invoiceDto.getRegisteredName());
		invoice.setRegisteredTin(invoiceDto.getRegisteredTin());
		invoice.setClientName(invoiceDto.getClientName());
		invoice.setClientTin(invoiceDto.getClientTin());
		invoice.setReceiptNumber(invoiceDto.getReceiptNumber());
		invoice.setClientPhone(invoiceDto.getClientPhone());
		invoice.setSdcId(invoiceDto.getSdcId());
		invoice.setStampDate(invoiceDto.getStampDate());
		invoice.setStampData(invoiceDto.getStampData());
		invoice.setTotalTaxAmount(invoiceDto.getTotalTaxAmount());
		invoice.setTotalAmount(invoiceDto.getTotalAmount());
		invoice.setPaidAmount(invoiceDto.getPaidAmount());
		invoice.setTransactionType(invoiceDto.getTransactionType());
		invoice.setPaymentMode(invoiceDto.getPaymentMode());
		invoice.setPlateNumber(invoiceDto.getPlateNumber());
		invoice.setErpCode(invoiceDto.getErpCode());
		return invoice;
	}

	public long countTaxReporterInvoices() {
		return taxReporterInvoiceRepository.count();
	}

	public long countTaxReporterInvoicesByRegisteredTin(String registeredTin) {
		return taxReporterInvoiceRepository.countByRegisteredTin(registeredTin);
	}

	public long countTaxReporterInvoicesBySdcId(String sdcId) {
		return taxReporterInvoiceRepository.countBySdcId(sdcId);
	}
}
