package nika.tax.reporter.postgres.domain;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransactionDto {

	private LocalDateTime dateTimeTrn;
	private String cardNumber;
	private String rfidNum;
	private String vehicleNumber;
	private String nameFirm;
	private String numberTerminal;
	private String trnGuid;

	public TransactionDto(LocalDateTime dateTimeTrn, String cardNumber, String rfidNum, String vehicleNumber,
			String nameFirm, String numberTerminal, String trnGuid) {
		this.dateTimeTrn = dateTimeTrn;
		this.cardNumber = cardNumber;
		this.rfidNum = rfidNum;
		this.vehicleNumber = vehicleNumber;
		this.nameFirm = nameFirm;
		this.numberTerminal = numberTerminal;
		this.trnGuid = trnGuid;
	}
}