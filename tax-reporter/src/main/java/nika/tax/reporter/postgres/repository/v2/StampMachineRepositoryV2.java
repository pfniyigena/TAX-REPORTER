package nika.tax.reporter.postgres.repository.v2;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import nika.tax.reporter.postgres.domain.StampMachine;

public interface StampMachineRepositoryV2
		extends JpaRepository<StampMachine, UUID>, JpaSpecificationExecutor<StampMachine> {
	@Query("select s.sdcId from StampMachine s where s.enabled = true")
	List<String> findAllEnabledSdcIds();
}
