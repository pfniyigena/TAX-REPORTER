package nika.tax.reporter.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;


@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InvoiceResponseDto {
    @JsonProperty("status")
    private String status;
    @JsonProperty("message")
    private String message;
}
