package nika.tax.reporter.domain;

import jakarta.persistence.*;
import lombok.*;

@Data
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "stamp_machine")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StampMachine extends AbstractEntity{
    @Column(name = "sdc_id",unique = true)
    private String sdcId;
    @Column(name = "location")
    private String location;
    @Column(name="enabled" )
    private Boolean enabled=Boolean.TRUE;
    @ManyToOne
    @JoinColumn(name = "institution_id")
    private Institution institution;

    @Transient
    private Long totalInvoices;

}
