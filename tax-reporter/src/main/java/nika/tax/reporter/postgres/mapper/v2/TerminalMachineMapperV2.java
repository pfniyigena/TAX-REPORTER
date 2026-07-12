package nika.tax.reporter.postgres.mapper.v2;

import nika.tax.reporter.postgres.domain.StampMachine;
import nika.tax.reporter.postgres.domain.TerminalMachine;
import nika.tax.reporter.postgres.dto.v2.TerminalMachineFormV2;

public final class TerminalMachineMapperV2 {

	private TerminalMachineMapperV2() {
	}

	public static TerminalMachineFormV2 toForm(TerminalMachine entity) {
		return TerminalMachineFormV2.builder().id(entity.getId()).posName(entity.getPosName()).posId(entity.getPosId())
				.posNumber(entity.getPosNumber()).addressName(entity.getAddressName())
				.addressDescription(entity.getAddressDescription()).sdcId(entity.getSdcId())
				.location(entity.getLocation()).enabled(entity.getEnabled())
				.stampMachineId(entity.getStampMachine() != null ? entity.getStampMachine().getId() : null).build();
	}

	public static void applyToEntity(TerminalMachineFormV2 form, TerminalMachine entity, StampMachine stampMachine) {
		entity.setPosName(blankToNull(form.getPosName()));
		entity.setPosId(form.getPosId());
		entity.setPosNumber(form.getPosNumber());
		entity.setAddressName(blankToNull(form.getAddressName()));
		entity.setAddressDescription(blankToNull(form.getAddressDescription()));
		entity.setSdcId(blankToNull(stampMachine.getSdcId()));
		entity.setLocation(blankToNull(form.getLocation()));
		entity.setEnabled(form.getEnabled() != null ? form.getEnabled() : Boolean.TRUE);
		entity.setStampMachine(stampMachine);
	}

	private static String blankToNull(String value) {
		return (value == null || value.isBlank()) ? null : value.trim();
	}
}
