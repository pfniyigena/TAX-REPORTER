package nika.tax.reporter.web.controller;

import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;
import nika.tax.reporter.postgres.domain.StampMachine;
import nika.tax.reporter.postgres.service.StampMachineService;
import nika.tax.reporter.postgres.service.TaxReporterInvoiceService;
import nika.tax.reporter.postgres.service.TerminalMachineService;

@Controller
@RequestMapping("/terminals")
public class TerminalMachinesController {
	private static final String LAYOUT_VIEW = "layout";
	private static final String LAYOUT_CONTENT_VIEW = "content";
	private final TerminalMachineService terminalMachineService;
    private  final StampMachineService  stampMachineService ;
    private  final TaxReporterInvoiceService taxReporterInvoiceService;

    public TerminalMachinesController(StampMachineService stampMachineService, TaxReporterInvoiceService taxReporterInvoiceService, TerminalMachineService terminalMachineService) {
        this.terminalMachineService = terminalMachineService;
		this.stampMachineService = stampMachineService;
        this.taxReporterInvoiceService = taxReporterInvoiceService;
    }

    @GetMapping
    public String institutions(Model model) {
        model.addAttribute("terminals", terminalMachineService.findAll());
        model.addAttribute("pageTitle", "Terminal Machines");
        model.addAttribute(LAYOUT_CONTENT_VIEW, "terminals/terminals");
        return LAYOUT_VIEW;
    }


    @GetMapping("/{id}")
    public String viewInstitution(@PathVariable String id, Model model) {
        StampMachine stampMachine = stampMachineService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Machine Id:" + id));
        stampMachine.setTotalInvoices(taxReporterInvoiceService.countTaxReporterInvoicesBySdcId(stampMachine.getSdcId()));
        model.addAttribute("stampMachine", stampMachine);
        model.addAttribute(LAYOUT_CONTENT_VIEW, "machines/viewMachine"); // Thymeleaf template name
        return LAYOUT_VIEW;
    }


    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        StampMachine stampMachine = stampMachineService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid stampMachine Id:" + id));
        model.addAttribute("stampMachine", stampMachine);
        model.addAttribute(LAYOUT_CONTENT_VIEW, "machines/editMachine"); // Thymeleaf template name
        return LAYOUT_VIEW;
    }


    @PostMapping("/{id}/edit")
    public String updateProduct(@PathVariable String id, @Valid @ModelAttribute("stampMachine") StampMachine stampMachine,
                                BindingResult result, Model model) {
        if (result.hasErrors()) {
            stampMachine.setId(UUID.fromString(id));
            model.addAttribute(LAYOUT_CONTENT_VIEW, "machines/editMachine");
            return LAYOUT_VIEW;
        }
        stampMachineService.save(stampMachine);
        return "redirect:/machines?success";
    }

}

