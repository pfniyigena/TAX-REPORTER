package nika.tax.reporter.postgres.mapper.v2;


import nika.tax.reporter.postgres.domain.TaxReporterInvoice;
import nika.tax.reporter.postgres.dto.v2.TaxReporterInvoiceFormV2;

public final class TaxReporterInvoiceMapperV2 {

    private TaxReporterInvoiceMapperV2() {
    }

    public static TaxReporterInvoiceFormV2 toForm(TaxReporterInvoice entity) {
        return TaxReporterInvoiceFormV2.builder()
                .id(entity.getId())
                .registeredName(entity.getRegisteredName())
                .registeredTin(entity.getRegisteredTin())
                .sdcId(entity.getSdcId())
                .clientTin(entity.getClientTin())
                .clientName(entity.getClientName())
                .clientPhone(entity.getClientPhone())
                .receiptNumber(entity.getReceiptNumber())
                .stampDate(entity.getStampDate())
                .stampData(entity.getStampData())
                .totalTaxAmount(entity.getTotalTaxAmount())
                .totalAmount(entity.getTotalAmount())
                .paidAmount(entity.getPaidAmount())
                .transactionType(entity.getTransactionType())
                .paymentMode(entity.getPaymentMode())
                .plateNumber(entity.getPlateNumber())
                .erpCode(entity.getErpCode())
                .processed(entity.getProcessed())
                .failureReason(entity.getFailureReason())
                .build();
    }

    public static void applyToEntity(TaxReporterInvoiceFormV2 form, TaxReporterInvoice entity) {
        entity.setRegisteredName(blankToNull(form.getRegisteredName()));
        entity.setRegisteredTin(blankToNull(form.getRegisteredTin()));
        entity.setSdcId(blankToNull(form.getSdcId()));
        entity.setClientTin(blankToNull(form.getClientTin()));
        entity.setClientName(blankToNull(form.getClientName()));
        entity.setClientPhone(blankToNull(form.getClientPhone()));
        entity.setReceiptNumber(form.getReceiptNumber());
        entity.setStampDate(form.getStampDate());
        entity.setStampData(blankToNull(form.getStampData()));
        entity.setTotalTaxAmount(form.getTotalTaxAmount());
        entity.setTotalAmount(form.getTotalAmount());
        entity.setPaidAmount(form.getPaidAmount());
        entity.setTransactionType(blankToNull(form.getTransactionType()));
        entity.setPaymentMode(blankToNull(form.getPaymentMode()));
        entity.setPlateNumber(blankToNull(form.getPlateNumber()));
        entity.setErpCode(blankToNull(form.getErpCode()));
        entity.setProcessed(form.getProcessed() != null ? form.getProcessed() : Boolean.FALSE);
        entity.setFailureReason(blankToNull(form.getFailureReason()));
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
