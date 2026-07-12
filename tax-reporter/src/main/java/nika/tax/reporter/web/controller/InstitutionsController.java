package nika.tax.reporter.web.controller;

import jakarta.validation.Valid;
import nika.tax.reporter.postgres.domain.Institution;
import nika.tax.reporter.postgres.service.InstitutionService;
import nika.tax.reporter.postgres.service.TaxReporterInvoiceService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/institutions")
public class InstitutionsController {
    private final InstitutionService institutionService;
    private final TaxReporterInvoiceService taxReporterInvoiceService;

    public InstitutionsController(InstitutionService institutionService, TaxReporterInvoiceService taxReporterInvoiceService) {
        this.institutionService = institutionService;
        this.taxReporterInvoiceService = taxReporterInvoiceService;
    }

    @GetMapping
    public String institutions(Model model) {
        model.addAttribute("institutions", institutionService.findAll());
        model.addAttribute("pageTitle", "Institutions");
        model.addAttribute("content", "institutions/institutions");
        return "layout";
    }

    @GetMapping("/{id}")
    public String viewInstitution(@PathVariable String id, Model model) {
        Institution institution = institutionService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid institution Id:" + id));
        institution.setTotalInvoices(taxReporterInvoiceService.countTaxReporterInvoicesByRegisteredTin(institution.getTinNumber()));
        model.addAttribute("institution", institution);
        model.addAttribute("content", "institutions/viewInstitution"); // Thymeleaf template name
        return "layout";
    }


    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        Institution institution = institutionService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid institution Id:" + id));
        model.addAttribute("institution", institution);
        model.addAttribute("content", "institutions/editInstitution"); // Thymeleaf template name
        return "layout";
    }


    @PostMapping("/{id}/edit")
    public String updateProduct(@PathVariable String id, @Valid @ModelAttribute("institution") Institution institution,
                                BindingResult result, Model model) {
        if (result.hasErrors()) {
            institution.setId(UUID.fromString(id));
            model.addAttribute("content", "institutions/editInstitution");
            return "layout";
        }
        institutionService.save(institution);
        return "redirect:/institutions?success";
    }

}

