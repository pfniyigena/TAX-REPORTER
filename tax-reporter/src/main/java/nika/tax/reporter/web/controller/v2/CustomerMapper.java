package nika.tax.reporter.web.controller.v2;


import nika.tax.reporter.postgres.domain.v2.Customer;
import nika.tax.reporter.postgres.dto.v2.CustomerFormV2;

public final class CustomerMapper {

    private CustomerMapper() {
    }

    public static CustomerFormV2 toForm(nika.tax.reporter.postgres.domain.v2.Customer entity) {
        return CustomerFormV2.builder()
                .id(entity.getId())
                .clientName(entity.getClientName())
                .clientTin(entity.getClientTin())
                .enabled(entity.getEnabled())
                .build();
    }

    public static void applyToEntity(CustomerFormV2 form, Customer entity) {
        entity.setClientName(blankToNull(form.getClientName()));
        entity.setClientTin(blankToNull(form.getClientTin()));
        entity.setEnabled(form.getEnabled() != null ? form.getEnabled() : Boolean.TRUE);
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
