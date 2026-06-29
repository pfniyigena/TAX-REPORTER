package nika.tax.reporter.controller;
import nika.tax.reporter.service.InstitutionService;
import nika.tax.reporter.service.StampMachineService;
import nika.tax.reporter.service.TaxReporterInvoiceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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

