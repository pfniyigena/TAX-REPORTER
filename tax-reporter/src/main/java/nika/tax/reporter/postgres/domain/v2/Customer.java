package nika.tax.reporter.postgres.domain.v2;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import nika.tax.reporter.postgres.domain.AbstractEntity;

@Data
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@Entity
@Table(name = "customer")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Customer extends AbstractEntity {
	private static final long serialVersionUID = 1L;
	@Column(name = "client_name", unique = true)
	private String clientName;
	@Column(name = "client_tin")
	private String clientTin;
	@Column(name = "client_id")
	private Integer clientId;
	@Column(name = "enabled")
	@Builder.Default
	private Boolean enabled = Boolean.TRUE;
	@Column(name = "allocated")
	@Builder.Default
	private Boolean allocated = Boolean.FALSE;
}
