package nika.tax.reporter.util;

import jakarta.servlet.http.HttpServletResponse;
import nika.tax.reporter.domain.TaxReporterInvoice;
import nika.tax.reporter.service.TaxReporterInvoiceService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.stream.Stream;

@RestController
public class ExcelExportController {

    private final TaxReporterInvoiceService invoiceService;

    public ExcelExportController(TaxReporterInvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }


    @GetMapping("/export/excel")
    public ResponseEntity<Void> exportExcel(HttpServletResponse response) throws IOException {

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"data.xlsx\"");

        //int maxRowsPerSheet = 1_048_576;
        int maxRowsPerSheet = 1_000;
        SXSSFWorkbook workbook = new SXSSFWorkbook();

        Sheet sheet = workbook.createSheet("Sheet1");
        int rowCount = 0;
        int sheetCount = 1;
        Row headerRow = sheet.createRow(rowCount++);
        headerRow.createCell(0).setCellValue("TIN");
        headerRow.createCell(1).setCellValue("SDC ID");
        headerRow.createCell(2).setCellValue("DATE");
        headerRow.createCell(3).setCellValue("STAMP DATA");
        headerRow.createCell(4).setCellValue("TAX");
        headerRow.createCell(5).setCellValue("TOTAL");
        try (Stream<TaxReporterInvoice> dataStream = invoiceService.streamAll()) {
            for (TaxReporterInvoice entity : (Iterable<TaxReporterInvoice>) dataStream::iterator) {
                if (rowCount >= maxRowsPerSheet) {
                    sheet = workbook.createSheet("Sheet" + (++sheetCount));
                    rowCount = 0;
                }
                Row row = sheet.createRow(rowCount++);
                row.createCell(0).setCellValue(entity.getRegisteredTin());
                row.createCell(1).setCellValue(entity.getSdcId());
                row.createCell(2).setCellValue(entity.getStampDate());
                row.createCell(3).setCellValue(entity.getStampData());
                row.createCell(4).setCellValue(entity.getTotalTaxAmount().doubleValue());
                row.createCell(5).setCellValue(entity.getTotalAmount().doubleValue());
                // Add more cells as needed
            }
        }
        workbook.write(response.getOutputStream());
        workbook.dispose();


        return ResponseEntity.ok().build();
    }
}

