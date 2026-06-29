package nika.tax.reporter.repository;

import nika.tax.reporter.domain.HelpTicket;
import nika.tax.reporter.domain.Institution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HelpTicketRepository extends JpaRepository<HelpTicket, UUID> {

}
