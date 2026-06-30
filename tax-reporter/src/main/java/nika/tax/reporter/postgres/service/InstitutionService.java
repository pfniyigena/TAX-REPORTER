package nika.tax.reporter.postgres.service;

import nika.tax.reporter.postgres.domain.Institution;
import nika.tax.reporter.postgres.repository.InstitutionRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class InstitutionService {
    private final InstitutionRepository institutionRepository;

    public InstitutionService(InstitutionRepository institutionRepository) {
        this.institutionRepository = institutionRepository;
    }
    public Institution getByTinNumber(String tinNumber){
        return  institutionRepository.getByTinNumber(tinNumber);
    }
    public List<Institution> findAll(){
        return  institutionRepository.findAll();
    }
    public long countInstitutions() {
        return institutionRepository.count();
    }

    public Optional<Institution> findById(String id) {
        return institutionRepository.findById(UUID.fromString(id));
    }

    public void save(Institution institution) {
        institutionRepository.save(institution);
    }
}
