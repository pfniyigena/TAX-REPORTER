package nika.tax.reporter.postgres.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true,callSuper=true)
@Entity
@Table(name = "institution")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Institution extends AbstractEntity{
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	@Column(name = "name")
    private String name;
    @Column(name = "tin_number",nullable = false)
    private String tinNumber;
    @Column(name="enabled" )
    @Builder.Default
    private Boolean enabled=Boolean.TRUE;

    @Transient
    private Long totalInvoices;
}
