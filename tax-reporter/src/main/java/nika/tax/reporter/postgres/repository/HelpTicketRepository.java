package nika.tax.reporter.postgres.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import nika.tax.reporter.postgres.domain.HelpTicket;

public interface HelpTicketRepository extends JpaRepository<HelpTicket, UUID> {

}
