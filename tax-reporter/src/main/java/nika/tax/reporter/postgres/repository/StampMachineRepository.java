package nika.tax.reporter.postgres.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import nika.tax.reporter.postgres.domain.StampMachine;

public interface StampMachineRepository extends JpaRepository<StampMachine, UUID> {
    StampMachine getBySdcId(String sdcId);
}
