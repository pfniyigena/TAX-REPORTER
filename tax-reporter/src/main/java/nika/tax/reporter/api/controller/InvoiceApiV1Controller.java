package nika.tax.reporter.api.controller;

import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.api.model.InvoiceDto;
import nika.tax.reporter.api.model.InvoiceResponseDto;
import nika.tax.reporter.postgres.domain.TaxReporterInvoice;
import nika.tax.reporter.postgres.service.TaxReporterInvoiceService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/invoices") // Version 1
@Slf4j
public class InvoiceApiV1Controller {

	private final TaxReporterInvoiceService invoiceService;

	public InvoiceApiV1Controller(TaxReporterInvoiceService invoiceService) {
		this.invoiceService = invoiceService;
	}

	@PostMapping
	public ResponseEntity<InvoiceResponseDto> createInvoice(@RequestBody InvoiceDto invoiceDto) {
		log.info("Saving----{}", invoiceDto);
		TaxReporterInvoice invoice = invoiceService.createInvoice(invoiceDto);
		if (invoice != null) {
			return ResponseEntity.ok(InvoiceResponseDto.builder().status("SUCCESS").build());
		} else {
			return ResponseEntity.ok(InvoiceResponseDto.builder().status("FAILED").build());
		}

	}

	@PostMapping("/bulk")
	public ResponseEntity<InvoiceResponseDto> createInvoices(@RequestBody List<InvoiceDto> invoiceDtos) {
		log.info("Saving Builk----{}", invoiceDtos.size());
		boolean result = invoiceService.createInvoices(invoiceDtos);
		if (result) {
			return ResponseEntity.ok(InvoiceResponseDto.builder().status("SUCCESS").build());
		} else {
			return ResponseEntity.ok(InvoiceResponseDto.builder().status("FAILED").build());
		}

	}
}
