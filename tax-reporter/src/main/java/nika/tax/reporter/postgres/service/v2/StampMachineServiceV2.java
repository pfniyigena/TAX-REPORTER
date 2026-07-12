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
import nika.tax.reporter.postgres.dto.v2.StampMachineFormV2;
import nika.tax.reporter.postgres.exception.v2.DuplicateValueException;
import nika.tax.reporter.postgres.mapper.v2.StampMachineMapperV2;
import nika.tax.reporter.postgres.repository.v2.StampMachineRepositoryV2;

@Service
@RequiredArgsConstructor
public class StampMachineServiceV2 {

    private final StampMachineRepositoryV2 repository;

    public Page<StampMachine> search(String q, Pageable pageable) {
        Specification<StampMachine> spec = Specification.allOf();
        if (StringUtils.hasText(q)) {
            String like = "%" + q.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(cb.coalesce(root.get("sdcId"), "")), like),
                    cb.like(cb.lower(cb.coalesce(root.get("location"), "")), like)));
        }
        return repository.findAll(spec, pageable);
    }

    public StampMachine getOrThrow(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No stamp machine found with id " + id));
    }

    public StampMachine create(StampMachineFormV2 form) {
        StampMachine entity = new StampMachine();
        StampMachineMapperV2.applyToEntity(form, entity);
        return saveOrThrowDuplicate(entity);
    }

    public StampMachine update(UUID id, StampMachineFormV2 form) {
        StampMachine entity = getOrThrow(id);
        StampMachineMapperV2.applyToEntity(form, entity);
        return saveOrThrowDuplicate(entity);
    }

    /** @return false if delete failed because a terminal machine still references this stamp machine. */
    public boolean delete(UUID id) {
        try {
            repository.deleteById(id);
            return true;
        } catch (DataIntegrityViolationException e) {
            return false;
        }
    }

    private StampMachine saveOrThrowDuplicate(StampMachine entity) {
        try {
            return repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateValueException(
                    "A stamp machine with serial number \"" + entity.getSdcId() + "\" already exists.");
        }
    }
}
