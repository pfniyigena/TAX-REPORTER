package nika.tax.reporter.postgres.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import nika.tax.reporter.postgres.domain.ApplicationModule;

import java.util.List;
import java.util.UUID;

public interface ApplicationModuleRepository extends JpaRepository<ApplicationModule, UUID> {
    List<ApplicationModule> findByEnabledTrue();
}
