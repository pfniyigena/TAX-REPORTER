package nika.tax.reporter.postgres.mapper.v2;


import nika.tax.reporter.postgres.domain.StampMachine;
import nika.tax.reporter.postgres.dto.v2.StampMachineFormV2;

public final class StampMachineMapperV2 {

    private StampMachineMapperV2() {
    }

    public static StampMachineFormV2 toForm(StampMachine entity) {
        return StampMachineFormV2.builder()
                .id(entity.getId())
                .sdcId(entity.getSdcId())
                .location(entity.getLocation())
                .enabled(entity.getEnabled())
                .build();
    }

    public static void applyToEntity(StampMachineFormV2 form, StampMachine entity) {
        entity.setSdcId(blankToNull(form.getSdcId()));
        entity.setLocation(blankToNull(form.getLocation()));
        entity.setEnabled(form.getEnabled() != null ? form.getEnabled() : Boolean.TRUE);
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
