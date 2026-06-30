package nika.tax.reporter.postgres.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "stamp_machine")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StampMachine extends AbstractEntity{
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	@Column(name = "sdc_id",unique = true)
    private String sdcId;
    @Column(name = "location")
    private String location;
    @Column(name="enabled" )
    @Builder.Default
    private Boolean enabled=Boolean.TRUE;
    @ManyToOne
    @JoinColumn(name = "institution_id")
    private Institution institution;
    @Transient
    private Long totalInvoices;

}
