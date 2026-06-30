package nika.tax.reporter.controller;

import jakarta.servlet.http.HttpServletResponse;
import nika.tax.reporter.postgres.domain.TaxReporterInvoice;
import nika.tax.reporter.postgres.service.StampMachineService;
import nika.tax.reporter.postgres.service.TaxReporterInvoiceService;
import nika.tax.reporter.util.MonthData;
import nika.tax.reporter.util.YearData;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Controller
public class TaxReporterInvoicesController {
    private final TaxReporterInvoiceService invoiceService;
    private final StampMachineService stampMachineService;

    public TaxReporterInvoicesController(TaxReporterInvoiceService invoiceService, StampMachineService stampMachineService) {
        this.invoiceService = invoiceService;
        this.stampMachineService = stampMachineService;
    }


    @GetMapping("/invoices")
    public String listInvoices(Model model,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.Direction.DESC, "stampDate");
        Page<TaxReporterInvoice> invoicePage = invoiceService.findAll(pageable);
        int totalPages = invoicePage.getTotalPages();
        int currentPage = invoicePage.getNumber();
        long totalRecords = invoicePage.getTotalElements();

        // Calculate start and end item numbers for current page
        int start = currentPage * size + 1;
        int end = Math.min(start + size - 1, (int) totalRecords);

        // Pagination window calculations
        int startPage = Math.max(0, currentPage - 2);
        int endPage = Math.min(totalPages - 1, currentPage + 2);

        if (endPage - startPage < 4) {
            if (startPage == 0) {
                endPage = Math.min(totalPages - 1, startPage + 4);
            } else if (endPage == totalPages - 1) {
                startPage = Math.max(0, endPage - 4);
            }
        }

        model.addAttribute("invoicePage", invoicePage);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalRecords", totalRecords);
        model.addAttribute("start", start);
        model.addAttribute("end", end);
        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);
        model.addAttribute("machines", stampMachineService.findAll());
        model.addAttribute("content", "invoices");
        return "layout";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("pageTitle", "Reports");
        model.addAttribute("machines", stampMachineService.findAll());
        model.addAttribute("months", getMonthData());
        model.addAttribute("years", getYearData());
        model.addAttribute("content", "reports");
        return "layout";
    }

    @PostMapping("/invoices/export/excel")
    public ResponseEntity<Void> exportExcel(HttpServletResponse response,@RequestParam("sdcId") String sdcId, @RequestParam("year") int year, @RequestParam("month") int month, @RequestParam("transactionType") String transactionType) throws IOException {
        String fileName = "Report-" + year + "-" + month + ".xlsx";
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");

        int maxRowsPerSheet = 1_048_576;
        int rowCount = 0;
        int sheetCount = 1;
        try (SXSSFWorkbook workbook = new SXSSFWorkbook()) {
			CellStyle dateCellStyle = workbook.createCellStyle();
			CreationHelper createHelper = workbook.getCreationHelper();
			dateCellStyle.setDataFormat(
			        createHelper.createDataFormat().getFormat("m/d/yy h:mm:ss"));
			CellStyle style = workbook.createCellStyle();
			Font font = workbook.createFont();
			font.setBold(true);
			style.setFont(font);
			Sheet sheet = workbook.createSheet("Sheet" + (sheetCount));
			Row headerRow = sheet.createRow(rowCount++);
			headerRow.createCell(0).setCellValue("TIN");
			headerRow.createCell(1).setCellValue("DATE");
			headerRow.createCell(2).setCellValue("CLIENT NAME");
			headerRow.createCell(3).setCellValue("CLIENT TIN");
			headerRow.createCell(4).setCellValue("INVOICE NUMBER");
			headerRow.createCell(5).setCellValue("NO TAX");
			headerRow.createCell(6).setCellValue("TAX");
			headerRow.createCell(7).setCellValue("TOTAL");
			headerRow.createCell(8).setCellValue("PLATE");
			headerRow.createCell(9).setCellValue("PAID");
			headerRow.createCell(10).setCellValue("MODE");
			for(int j = 0; j<=10; j++)
			    headerRow.getCell(j).setCellStyle(style);
			try (Stream<TaxReporterInvoice> dataStream = invoiceService.monthlyReport(sdcId,year, month,transactionType)) {
			    for (TaxReporterInvoice entity : (Iterable<TaxReporterInvoice>) dataStream::iterator) {
			        if (rowCount >= maxRowsPerSheet) {
			            sheet = workbook.createSheet("Sheet" + (++sheetCount));
			            rowCount = 0;
			        }
			        Row row = sheet.createRow(rowCount++);
			        row.createCell(0).setCellValue(entity.getRegisteredTin());
			        Cell cell=row.createCell(1);
			        cell.setCellValue(entity.getStampDate());
			        cell.setCellStyle(dateCellStyle);
			        row.createCell(2).setCellValue(entity.getClientName());
			        row.createCell(3).setCellValue(entity.getClientTin());
			        row.createCell(4).setCellValue(entity.getStampNumber());
			        row.createCell(5).setCellValue((entity.getTotalAmount().doubleValue() - entity.getTotalTaxAmount().doubleValue()));
			        row.createCell(6).setCellValue(entity.getTotalTaxAmount().doubleValue());
			        row.createCell(7).setCellValue(entity.getTotalAmount().doubleValue());
			        row.createCell(8).setCellValue(entity.getPlateNumber());
					row.createCell(9).setCellValue(entity.getPaidAmount().doubleValue());
					row.createCell(10).setCellValue(entity.getPaymentMode());
			    }
			}
			workbook.write(response.getOutputStream());
			workbook.dispose();
		}
        return ResponseEntity.ok().build();
    }

    private List<YearData> getYearData() {

        List<YearData> yearDataList = new ArrayList<>();
        yearDataList.add(YearData.builder().name(2025).build());
        yearDataList.add(YearData.builder().name(2024).build());
        yearDataList.add(YearData.builder().name(2023).build());
        return yearDataList;
    }

    private List<MonthData> getMonthData() {

        List<MonthData> yearDataList = new ArrayList<>();
        yearDataList.add(MonthData.builder().name(12).build());
        yearDataList.add(MonthData.builder().name(11).build());
        yearDataList.add(MonthData.builder().name(10).build());
        yearDataList.add(MonthData.builder().name(9).build());
        yearDataList.add(MonthData.builder().name(8).build());
        yearDataList.add(MonthData.builder().name(7).build());
        yearDataList.add(MonthData.builder().name(6).build());
        yearDataList.add(MonthData.builder().name(5).build());
        yearDataList.add(MonthData.builder().name(4).build());
        yearDataList.add(MonthData.builder().name(3).build());
        yearDataList.add(MonthData.builder().name(2).build());
        yearDataList.add(MonthData.builder().name(1).build());
        return yearDataList;
    }
}

