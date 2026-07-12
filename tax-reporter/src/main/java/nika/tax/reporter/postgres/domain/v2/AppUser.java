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
@ToString(exclude = "password")
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@Entity
@Table(name = "app_user")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppUser extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@Column(name = "username", nullable = false, unique = true)
	private String username;

	@Column(name = "password", nullable = false)
	private String password;

	@Column(name = "full_name")
	private String fullName;

	/** Simple single-role model, e.g. "ROLE_ADMIN" or "ROLE_ANALYST". */
	@Column(name = "role", nullable = false)
	private String role;

	@Column(name = "enabled")
	@Builder.Default
	private Boolean enabled = Boolean.TRUE;
}
