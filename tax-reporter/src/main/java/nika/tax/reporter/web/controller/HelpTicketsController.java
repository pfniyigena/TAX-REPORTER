package nika.tax.reporter.web.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import nika.tax.reporter.postgres.domain.HelpTicket;
import nika.tax.reporter.postgres.domain.Institution;
import nika.tax.reporter.postgres.domain.enums.ETicketStatus;
import nika.tax.reporter.postgres.domain.enums.ETicketType;
import nika.tax.reporter.postgres.service.HelpTicketService;
import nika.tax.reporter.postgres.service.InstitutionService;

@Controller
@RequestMapping("/tickets")
public class HelpTicketsController {

    private final HelpTicketService helpTicketService;
    private final InstitutionService institutionService;

    public HelpTicketsController(HelpTicketService helpTicketService, InstitutionService institutionService) {
        this.helpTicketService = helpTicketService;
        this.institutionService = institutionService;
    }


    @GetMapping
    public String tickets(Model model) {
        model.addAttribute("tickets", helpTicketService.findAll());
        model.addAttribute("pageTitle", "Tickets");
        model.addAttribute("content", "tickets/list");
        return "layout";
    }
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        loadModelAttributes(model);
        model.addAttribute("ticket", new HelpTicket());
        model.addAttribute("pageTitle", "Ticket");
        model.addAttribute("content", "tickets/form");
        return "layout";
    }
    @PostMapping("/save")
    public String saveProduct(@ModelAttribute HelpTicket ticket) {
        if (ticket.getId() != null) {
            HelpTicket existingTicket = helpTicketService.findbyId(ticket.getId()).orElseThrow(() -> new RuntimeException("User not found"));;
            if (existingTicket != null) {
                existingTicket.setNote(ticket.getNote());
                existingTicket.setComment(ticket.getComment());
                existingTicket.setTicketStatus(ticket.getTicketStatus());
                existingTicket.setDuration(ticket.getDuration());
                helpTicketService.saveTicket(existingTicket);
            }
        } else {
            helpTicketService.saveTicket(ticket);
        }
        return "redirect:/tickets";
    }
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        HelpTicket ticket = helpTicketService.findbyId(UUID.fromString(id)).orElseThrow(() -> new RuntimeException("User not found"));
        loadModelAttributes(model);
        model.addAttribute("ticket", ticket);
        model.addAttribute("pageTitle", "Ticket");
        model.addAttribute("content", "tickets/form");
        return "layout";
    }
    @GetMapping("/view/{id}")
    public String showView(@PathVariable String id, Model model) {
        HelpTicket ticket = helpTicketService.findbyId(UUID.fromString(id)).orElseThrow(() -> new RuntimeException("User not found"));
        loadModelAttributes(model);
        model.addAttribute("ticket", ticket);
        model.addAttribute("pageTitle", "Ticket");
        model.addAttribute("content", "tickets/view");
        return "layout";
    }
    private void loadModelAttributes(Model model) {
        List<Institution> institutions = institutionService.findAll();
        model.addAttribute("institutions", institutions);
        model.addAttribute("types", ETicketType.values());
        model.addAttribute("statuses", ETicketStatus.values());

    }
}

