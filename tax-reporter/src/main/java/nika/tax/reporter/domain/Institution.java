package nika.tax.reporter.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.*;

@Data
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "institution")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Institution extends AbstractEntity{
    @Column(name = "name")
    private String name;
    @Column(name = "tin_number",nullable = false)
    private String tinNumber;
    @Column(name="enabled" )
    private Boolean enabled=Boolean.TRUE;

    @Transient
    private Long totalInvoices;
}
