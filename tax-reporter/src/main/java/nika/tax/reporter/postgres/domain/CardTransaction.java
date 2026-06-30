package nika.tax.reporter.postgres.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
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
@Table(name = "card_transaction")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CardTransaction extends AbstractEntity{
	private static final long serialVersionUID = 1L;
	@Column(name = "date_time_trn")
	private LocalDateTime dateTimeTrn;
	@Column(name = "card_number")
	private String cardNumber;
	@Column(name = "rfid_num")
	private String rfidNum;
	@Column(name = "vehicle_number")
	private String vehicleNumber;
	@Column(name = "name_firm")
	private String nameFirm;
	@Column(name = "number_terminal")
	private String numberTerminal;
	@Column(name = "trn_guid")
	private String trnGuid;


}
