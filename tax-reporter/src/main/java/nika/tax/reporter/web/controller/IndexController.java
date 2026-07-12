package nika.tax.reporter.web.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import nika.tax.reporter.postgres.service.InstitutionService;
import nika.tax.reporter.postgres.service.StampMachineService;
import nika.tax.reporter.postgres.service.TaxReporterInvoiceService;

@Controller
public class IndexController {
    private  final InstitutionService institutionService;
    private  final StampMachineService stampMachineService;

    private final TaxReporterInvoiceService taxReporterInvoiceService;

    public IndexController(InstitutionService institutionService, StampMachineService stampMachineService, TaxReporterInvoiceService taxReporterInvoiceService) {
        this.institutionService = institutionService;
        this.stampMachineService = stampMachineService;
        this.taxReporterInvoiceService = taxReporterInvoiceService;
    }

    @GetMapping("/")
    public String index(Model model) {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("institutionSize", institutionService.countInstitutions());
        model.addAttribute("machineSize", stampMachineService.countStampMachines());
        model.addAttribute("invoiceSize", taxReporterInvoiceService.countTaxReporterInvoices());
        model.addAttribute("content", "dashboard");
        return "layout";
    }
}

