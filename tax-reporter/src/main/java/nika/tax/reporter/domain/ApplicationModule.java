package nika.tax.reporter.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "application_module")
@AllArgsConstructor
@NoArgsConstructor
public class   ApplicationModule extends AbstractEntity{
    @Column(name="name" )
    private String name;
    @Column(name="url" )
    private String url;
    @Column(name="enabled" )
    private Boolean enabled=Boolean.TRUE;
}
