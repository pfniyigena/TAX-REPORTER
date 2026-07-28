package nika.tax.reporter.postgres.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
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
@Table(name = "card_transaction")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CardTransaction extends AbstractEntity {
	private static final long serialVersionUID = 1L;
	@Column(name = "date_time_txs")
	private LocalDateTime dateTimeTransaction;
	@Column(name = "client_name", nullable = true)
	private String clientName;
	@Column(name = "card_number", nullable = true)
	private String cardNumber;
	@Column(name = "plate_number", nullable = true)
	private String plateNumber;
	@Column(name = "pos_name", nullable = true)
	private String posName;
	@Column(name = "pos_number")
	private Integer posNumber;
	@Column(name = "address_name", nullable = true)
	private String addressName;
	@Column(name = "address_description", nullable = true)
	private String addressDescription;
	@Column(name = "service_name", nullable = true)
	private String serviceName;
	@Column(name = "quantity")
	private BigDecimal quantity;
	@Column(name = "unit_price")
	private BigDecimal unitPrice;
	@Column(name = "total_amount")
	private BigDecimal totalAmount;
	@Column(name = "tag_number", nullable = true)
	private String tagNumber;
	@Column(name = "pos_id")
	private Integer posId;
	@Column(name = "service_id")
	private Integer serviceId;
	@Column(name = "client_id")
	private Integer clientId;
	@Column(name = "address_id")
	private Integer addressId;
	@Column(name = "trn_guid", unique = true)
	private String transactionGuid;
	@Column(name = "sdc_id")
	private String sdcId;
	@Column(name = "stamp_data")
	private String stampData;
	@Column(name = "processed")
	@Builder.Default
	private Boolean processed = Boolean.FALSE;
	@Column(name = "success")
	@Builder.Default
	private Boolean success = Boolean.FALSE;
	@Column(name = "allocated")
	@Builder.Default
	private Boolean allocated = Boolean.FALSE;
	@Transient
	@Getter(AccessLevel.NONE)
	private String stampNumber;
	@Transient
	@Getter(AccessLevel.NONE)
	private String ebmNumber;
	@ManyToOne
	@JoinColumn(name = "machine_id")
	private TerminalMachine machine;
	@ManyToOne
	@JoinColumn(name = "customer_id")
	private Customer customer;
	@ManyToOne
	@OneToMany(mappedBy = "transaction")
	@Builder.Default
	private List<DepositCardTransaction> depositAllocations = new ArrayList<>();

	public String getStampNumber() {
		if (this.stampData != null && !this.stampData.isEmpty())
			this.stampNumber = this.stampData.split(",")[0] + "/" + this.stampData.split(",")[1] + "/"
					+ this.stampData.split(",")[3];
		return this.stampNumber;
	}

	public String getEbmNumber() {
		String st = "";

		for (DepositCardTransaction allocation : depositAllocations) {
			if (allocation.getDeposit() != null && allocation.getDeposit().getStampData() != null) {
				String[] stampParts = allocation.getDeposit().getStampData().split(",");
				if (stampParts.length >= 4) {
					st = stampParts[0] + "/" + stampParts[1] + "/" + stampParts[3];
					break; // Exit the loop after finding the first valid stamp data
				}
			}

		}
		this.ebmNumber = st;
		return this.ebmNumber;
	}
}
