package nika.tax.reporter.postgres.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.*;
import nika.tax.reporter.postgres.domain.v2.Customer;

@Data
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@Entity
@Table(name = "customer_deposit")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerDeposit extends AbstractEntity {
	private static final long serialVersionUID = 1L;
	@Column(name = "date_time_txs")
	private LocalDateTime dateTimeTransaction;
	@Column(name = "client_name", nullable = true)
	private String clientName;
	@Column(name = "service_name", nullable = true)
	private String serviceName;
	@Column(name = "total_amount")
	@Builder.Default
	private BigDecimal totalAmount=BigDecimal.ZERO;;
	@Column(name = "current_balance")
	@Builder.Default
	private BigDecimal currentBalance=BigDecimal.ZERO;;
	@Column(name = "service_id")
	private Integer serviceId;
	@Column(name = "client_id")
	private Integer clientId;
	@Column(name = "trn_guid", unique = true)
	private String transactionGuid;
	@Column(name = "stamp_data")
	private String stampData;
	@Column(name = "sap_reference")
	private String sapReference;
	@Column(name = "processed")
	@Builder.Default
	private Boolean processed = Boolean.FALSE;
	@Transient
	@Getter(AccessLevel.NONE)
	private String stampNumber;
	@ManyToOne
	@JoinColumn(name = "customer_id")
	private Customer customer;
    @OneToMany(mappedBy = "deposit")
    @Builder.Default
    private List<DepositCardTransaction> allocations = new ArrayList<>();
	public String getStampNumber() {
        if (this.stampData != null && !this.stampData.isEmpty())
            this.stampNumber = this.stampData.split(",")[0] + "/" + this.stampData.split(",")[1]+"/"+ this.stampData.split(",")[3];
        return this.stampNumber;
    }

}
