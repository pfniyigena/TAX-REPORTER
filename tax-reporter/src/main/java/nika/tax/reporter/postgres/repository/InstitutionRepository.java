package nika.tax.reporter.postgres.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import nika.tax.reporter.postgres.domain.Institution;

public interface InstitutionRepository extends JpaRepository<Institution, UUID> {
    Institution getByTinNumber(String tinNumber);
}
