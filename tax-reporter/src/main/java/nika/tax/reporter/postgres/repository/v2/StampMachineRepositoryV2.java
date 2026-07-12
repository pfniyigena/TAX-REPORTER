package nika.tax.reporter.postgres.repository.v2;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import nika.tax.reporter.postgres.domain.StampMachine;

public interface StampMachineRepositoryV2 extends JpaRepository<StampMachine, UUID>, JpaSpecificationExecutor<StampMachine>  {
}
