package nika.tax.reporter.postgres.mapper.v2;
 
import nika.tax.reporter.postgres.domain.v2.Customer;
import nika.tax.reporter.postgres.dto.v2.CustomerFormV2;

public final class CustomerMapperV2 {

    private CustomerMapperV2() {
    }

    public static CustomerFormV2 toForm(Customer entity) {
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
