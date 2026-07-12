package nika.tax.reporter.web.controller;
import nika.tax.reporter.postgres.domain.ApplicationModule;
import nika.tax.reporter.postgres.repository.ApplicationModuleRepository;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.util.List;

@ControllerAdvice
public class GlobalControllerAdvice {


    private final ApplicationModuleRepository applicationModuleRepository;

    public GlobalControllerAdvice(ApplicationModuleRepository applicationModuleRepository) {
        this.applicationModuleRepository = applicationModuleRepository;
    }

    @ModelAttribute("enabledModules")
    public List<ApplicationModule> getEnabledModules() {
        return applicationModuleRepository.findByEnabledTrue();
    }
}
