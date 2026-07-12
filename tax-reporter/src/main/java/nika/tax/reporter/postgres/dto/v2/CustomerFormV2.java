package nika.tax.reporter.postgres.dto.v2;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerFormV2 {

    private UUID id;

    @NotBlank(message = "Client name is required")
    private String clientName;

    private String clientTin;

    @Builder.Default
    private Boolean enabled = Boolean.TRUE;
}
