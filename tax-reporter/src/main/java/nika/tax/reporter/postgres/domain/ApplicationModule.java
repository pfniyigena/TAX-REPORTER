package nika.tax.reporter.postgres.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true,callSuper = true)
@Entity
@Table(name = "application_module")
@AllArgsConstructor
@NoArgsConstructor
public class   ApplicationModule extends AbstractEntity{
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	@Column(name="name" )
    private String name;
    @Column(name="url" )
    private String url;
    @Column(name="enabled" )
    private Boolean enabled=Boolean.TRUE;
}
