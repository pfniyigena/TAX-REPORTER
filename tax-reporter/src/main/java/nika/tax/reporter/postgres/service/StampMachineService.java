package nika.tax.reporter.postgres.service;

import nika.tax.reporter.postgres.domain.StampMachine;
import nika.tax.reporter.postgres.repository.StampMachineRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class StampMachineService {
    private final StampMachineRepository stampMachineRepository;

    public StampMachineService(StampMachineRepository stampMachineRepository) {
        this.stampMachineRepository = stampMachineRepository;
    }
    @Transactional(readOnly = true)
    public StampMachine getBySdcId(String sdcId){
        return  stampMachineRepository.getBySdcId(sdcId);
    }
    public List<StampMachine> findAll(){
        return stampMachineRepository.findAll();
    }
    public long countStampMachines() {
        return stampMachineRepository.count();
    }

    public Optional<StampMachine> findById(String id) {
      return   stampMachineRepository.findById(UUID.fromString(id));
    }

    public void save(StampMachine stampMachine) {
        StampMachine stampMachineToUpdate=stampMachineRepository.getReferenceById(stampMachine.getId());
        stampMachineToUpdate.setLocation(stampMachine.getLocation());
        stampMachineRepository.save(stampMachineToUpdate);
    }
}
