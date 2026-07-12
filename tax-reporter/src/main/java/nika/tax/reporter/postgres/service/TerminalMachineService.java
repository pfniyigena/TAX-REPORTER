package nika.tax.reporter.postgres.service;

import java.util.List;

import org.springframework.stereotype.Service;

import nika.tax.reporter.postgres.domain.TerminalMachine;
import nika.tax.reporter.postgres.repository.TerminalMachineRepository;

@Service
public class TerminalMachineService {
	
	private final TerminalMachineRepository terminalMachineRepository;
	
	public TerminalMachineService(TerminalMachineRepository terminalMachineRepository) {
		this.terminalMachineRepository = terminalMachineRepository;
	}

	public List<TerminalMachine> findAll() {
		return terminalMachineRepository.findAll();
	}

}
