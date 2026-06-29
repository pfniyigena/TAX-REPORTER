package nika.tax.reporter.repository;

import nika.tax.reporter.domain.ApplicationModule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApplicationModuleRepository extends JpaRepository<ApplicationModule, UUID> {
    List<ApplicationModule> findByEnabledTrue();
}
