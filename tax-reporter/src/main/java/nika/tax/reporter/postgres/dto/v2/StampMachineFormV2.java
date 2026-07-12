package nika.tax.reporter.postgres.dto.v2;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StampMachineFormV2 {
    private UUID id;
    //@NotBlank(message = "Serial number is required")
    private String sdcId;
    private String location;
    @Builder.Default
    private Boolean enabled = Boolean.TRUE;
}
