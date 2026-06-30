package nika.tax.reporter.util;
import jakarta.servlet.http.HttpServletResponse;
import nika.tax.reporter.postgres.domain.TaxReporterInvoice;
import nika.tax.reporter.postgres.repository.TaxReporterInvoiceRepository;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.stream.Stream;

@RestController
public class CSVExportController {

    private final TaxReporterInvoiceRepository invoiceRepository;

    public CSVExportController(TaxReporterInvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }


    @GetMapping("/export/csv")
    public ResponseEntity<Void> exportCsv(HttpServletResponse response) throws IOException {

        response.setContentType("text/csv");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"data.csv\"");

        try (PrintWriter writer = response.getWriter();
             @SuppressWarnings("deprecation")
			 CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader("Column1", "Column2"))) {

            try (Stream<TaxReporterInvoice> dataStream = invoiceRepository.streamAll()) {
                dataStream.forEach(entity -> {
                    try {
                        csvPrinter.printRecord(entity.getId(), entity.getId());
                    } catch (IOException e) {
                        throw new RuntimeException("Error writing CSV record", e);
                    }
                });
            }
        }
        return ResponseEntity.ok().build();
    }
}

