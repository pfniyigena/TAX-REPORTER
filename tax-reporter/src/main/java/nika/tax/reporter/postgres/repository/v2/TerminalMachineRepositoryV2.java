package nika.tax.reporter.postgres.repository.v2;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import nika.tax.reporter.postgres.domain.TerminalMachine;

public interface TerminalMachineRepositoryV2
        extends JpaRepository<TerminalMachine, UUID>, JpaSpecificationExecutor<TerminalMachine> {
}
