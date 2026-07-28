package nika.tax.reporter.postgres.mapper.v2;
import nika.tax.reporter.postgres.domain.CustomerDeposit;
import nika.tax.reporter.postgres.dto.v2.CustomerDepositFormV2;

public final class CustomerDepositMapperV2 {

    private CustomerDepositMapperV2() {
    }

    public static CustomerDepositFormV2 toForm(CustomerDeposit entity) {
        return CustomerDepositFormV2.builder()
                .id(entity.getId())
                .dateTimeTransaction(entity.getDateTimeTransaction())
                .clientName(entity.getClientName())
                .serviceName(entity.getServiceName())
                .totalAmount(entity.getTotalAmount())
                .serviceId(entity.getServiceId())
                .clientId(entity.getClientId())
                .transactionGuid(entity.getTransactionGuid())
                .stampData(entity.getStampData())
                .sapReference(entity.getSapReference())
                .processed(entity.getProcessed())
                .build();
    }

    /** Does not touch customer — same as CardTransactionMapper, that relation isn't exposed on this form. */
    public static void applyToEntity(CustomerDepositFormV2 form, CustomerDeposit entity) {
        entity.setDateTimeTransaction(form.getDateTimeTransaction());
        entity.setClientName(blankToNull(form.getClientName()));
        entity.setServiceName(blankToNull(form.getServiceName()));
        entity.setTotalAmount(form.getTotalAmount());
        entity.setServiceId(form.getServiceId());
        entity.setClientId(form.getClientId());
        entity.setTransactionGuid(blankToNull(form.getTransactionGuid()));
        entity.setStampData(blankToNull(form.getStampData()));
        entity.setSapReference(blankToNull(form.getSapReference()));
        entity.setProcessed(form.getProcessed() != null ? form.getProcessed() : Boolean.FALSE);
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
