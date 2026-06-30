package nika.tax.reporter.oracle.repository;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CardTransactionDto {
	private LocalDateTime dateTimeTrn;
	private String cardNumber;
	private String rfidNum;
	private String vehicleNumber;
	private String nameFirm;
	private String numberTerminal;
	private String trnGuid;

}
