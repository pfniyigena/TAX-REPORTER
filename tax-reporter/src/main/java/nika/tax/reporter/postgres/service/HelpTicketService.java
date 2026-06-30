package nika.tax.reporter.postgres.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import nika.tax.reporter.postgres.domain.HelpTicket;
import nika.tax.reporter.postgres.domain.Institution;
import nika.tax.reporter.postgres.domain.enums.ETicketStatus;
import nika.tax.reporter.postgres.repository.HelpTicketRepository;
import nika.tax.reporter.postgres.repository.InstitutionRepository;

@Service
public class HelpTicketService {
    private final HelpTicketRepository helpTicketRepository;
    private final InstitutionRepository institutionRepository;

    public HelpTicketService(HelpTicketRepository helpTicketRepository, InstitutionRepository institutionRepository) {
        this.helpTicketRepository = helpTicketRepository;
        this.institutionRepository = institutionRepository;
    }

    public List<HelpTicket> findAll() {
        return helpTicketRepository.findAll();
    }

    public Optional<HelpTicket> findbyId(UUID id) {

        return helpTicketRepository.findById(id);
    }

    public void saveTicket(HelpTicket ticket) {

        if (ticket.getInstitution() != null) {
            UUID institutionId = ticket.getInstitution().getId();
            Institution category = institutionRepository.findById(institutionId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid Institution ID: " + institutionId));
            ticket.setInstitution(category);
        }
        if (ticket.getId() == null) {
            ticket.setTicketStatus(ETicketStatus.PENDING);
            ticket.setStartDate(LocalDateTime.now());

        }
        if (ticket.getTicketStatus().equals(ETicketStatus.CLOSE)) {
            ticket.setEndDate(LocalDateTime.now());
        }
        helpTicketRepository.save(ticket);

    }
}
