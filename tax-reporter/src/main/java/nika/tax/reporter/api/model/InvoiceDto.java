package nika.tax.reporter.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceDto {
    @JsonProperty("registered_name" )
    private String registeredName;
    @JsonProperty("registered_tin" )
    private String registeredTin;
    @JsonProperty("sdc_id" )
    private String sdcId;
    @JsonProperty("client_tin" )
    private String clientTin;
    @JsonProperty("client_name" )
    private String clientName;
    @JsonProperty("client_phone" )
    private String clientPhone;
    @JsonProperty("receipt_number")
    private Long receiptNumber;
    @JsonProperty("stamp_date")
    private LocalDateTime stampDate;
    @JsonProperty("stamp_data")
    private String stampData;
    @JsonProperty("total_tax_amount" )
    private BigDecimal totalTaxAmount;
    @JsonProperty("total_amount" )
    private BigDecimal totalAmount;
    @JsonProperty("transaction_type" )
    private String transactionType;
}
