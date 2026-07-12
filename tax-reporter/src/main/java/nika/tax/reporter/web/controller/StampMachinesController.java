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

@Controller
@RequestMapping("/machines")
public class StampMachinesController {
    private  final StampMachineService  stampMachineService ;
    private  final TaxReporterInvoiceService taxReporterInvoiceService;

    public StampMachinesController(StampMachineService stampMachineService, TaxReporterInvoiceService taxReporterInvoiceService) {
        this.stampMachineService = stampMachineService;
        this.taxReporterInvoiceService = taxReporterInvoiceService;
    }

    @GetMapping
    public String institutions(Model model) {
        model.addAttribute("machines", stampMachineService.findAll());
        model.addAttribute("pageTitle", "Machines");
        model.addAttribute("content", "machines/machines");
        return "layout";
    }


    @GetMapping("/{id}")
    public String viewInstitution(@PathVariable String id, Model model) {
        StampMachine stampMachine = stampMachineService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Machine Id:" + id));
        stampMachine.setTotalInvoices(taxReporterInvoiceService.countTaxReporterInvoicesBySdcId(stampMachine.getSdcId()));
        model.addAttribute("stampMachine", stampMachine);
        model.addAttribute("content", "machines/viewMachine"); // Thymeleaf template name
        return "layout";
    }


    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        StampMachine stampMachine = stampMachineService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid stampMachine Id:" + id));
        model.addAttribute("stampMachine", stampMachine);
        model.addAttribute("content", "machines/editMachine"); // Thymeleaf template name
        return "layout";
    }


    @PostMapping("/{id}/edit")
    public String updateProduct(@PathVariable String id, @Valid @ModelAttribute("stampMachine") StampMachine stampMachine,
                                BindingResult result, Model model) {
        if (result.hasErrors()) {
            stampMachine.setId(UUID.fromString(id));
            model.addAttribute("content", "machines/editMachine");
            return "layout";
        }
        stampMachineService.save(stampMachine);
        return "redirect:/machines?success";
    }

}

