package nika.tax.reporter.postgres.service.v2;

import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

import nika.tax.reporter.postgres.domain.StampMachine;
import nika.tax.reporter.postgres.domain.TerminalMachine;
import nika.tax.reporter.postgres.dto.v2.TerminalMachineFormV2;
import nika.tax.reporter.postgres.mapper.v2.TerminalMachineMapperV2;
import nika.tax.reporter.postgres.repository.StampMachineRepository;
import nika.tax.reporter.postgres.repository.v2.TerminalMachineRepositoryV2;

@Service
@RequiredArgsConstructor
public class TerminalMachineServiceV2 {

    private final TerminalMachineRepositoryV2 repository;
    private final StampMachineRepository stampMachineRepository;

    public Page<TerminalMachine> search(String q, Pageable pageable) {
        Specification<TerminalMachine> spec = Specification.where(null);
        if (StringUtils.hasText(q)) {
            String like = "%" + q.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(cb.coalesce(root.get("posName"), "")), like),
                    cb.like(cb.lower(cb.coalesce(root.get("sdcId"), "")), like),
                    cb.like(cb.lower(cb.coalesce(root.get("location"), "")), like)));
        }
        return repository.findAll(spec, pageable);
    }

    public TerminalMachine getOrThrow(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No terminal machine found with id " + id));
    }

    public TerminalMachine create(TerminalMachineFormV2 form) {
        TerminalMachine entity = new TerminalMachine();
        TerminalMachineMapperV2.applyToEntity(form, entity, resolveStampMachine(form.getStampMachineId()));
        return repository.save(entity);
    }

    public TerminalMachine update(UUID id, TerminalMachineFormV2 form) {
        TerminalMachine entity = getOrThrow(id);
        TerminalMachineMapperV2.applyToEntity(form, entity, resolveStampMachine(form.getStampMachineId()));
        return repository.save(entity);
    }

    /** @return false if delete failed because transactions still reference this machine. */
    public boolean delete(UUID id) {
        try {
            repository.deleteById(id);
            return true;
        } catch (DataIntegrityViolationException e) {
            return false;
        }
    }

    private StampMachine resolveStampMachine(UUID stampMachineId) {
        return stampMachineId != null ? stampMachineRepository.findById(stampMachineId).orElse(null) : null;
    }
}
