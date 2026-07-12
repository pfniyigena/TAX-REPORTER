package nika.tax.reporter.postgres.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import nika.tax.reporter.postgres.domain.TerminalMachine;

public interface TerminalMachineRepository extends JpaRepository<TerminalMachine, UUID> {
	Optional<TerminalMachine> getByPosNumber(Integer posNumber);
}
