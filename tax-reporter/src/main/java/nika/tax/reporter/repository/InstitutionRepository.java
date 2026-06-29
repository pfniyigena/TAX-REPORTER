package nika.tax.reporter.repository;

import nika.tax.reporter.domain.Institution;
import nika.tax.reporter.domain.StampMachine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InstitutionRepository extends JpaRepository<Institution, UUID> {
    Institution getByTinNumber(String tinNumber);
}
