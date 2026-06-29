package nika.tax.reporter.repository;

import nika.tax.reporter.domain.ApplicationModule;
import nika.tax.reporter.domain.StampMachine;
import nika.tax.reporter.domain.TaxReporterInvoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StampMachineRepository extends JpaRepository<StampMachine, UUID> {
    StampMachine getBySdcId(String sdcId);
}
