package nika.tax.reporter.oracle.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OracleCardTransactionRepository {

	private final JdbcTemplate jdbcTemplate;

	public OracleCardTransactionRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<CardTransactionDto> findAll() {
		String sql = """
				SELECT
				    TO_TIMESTAMP(
				        TO_CHAR(trz.DATE_TRN, 'DD.MM.YYYY') || ' ' || trz.TIME_TRN,
				        'DD.MM.YYYY HH24:MI:SS'
				    ) AS date_time_trn,
				    trz.CARD_NUMBER,
				    mcrd.RFID_NUM,
				    mcrd.VEHICLE_NUMBER,
				    fr.NAME_FIRM,
				    trz.NUMBER_TERMINAL,
				    trz.TRN_GUID
				FROM v_ecfil139 trz
				LEFT JOIN v_oc_mifare_card mcrd
				       ON mcrd.RFID_NUM = trz.RFID_NUM
				JOIN v_ecfil002 fr
				     ON fr.ID_FIRM = trz.ID_CLIENT
				WHERE trz.REASON_CHANGE IN (11, 24, 25)
				  AND trz.ID_BELONGING = 2
				""";
		return jdbcTemplate.query(sql,
				(rs, rowNum) -> new CardTransactionDto(rs.getObject("date_time_trn", LocalDateTime.class),
						rs.getString("CARD_NUMBER"), rs.getString("RFID_NUM"), rs.getString("vehicle_number"),
						rs.getString("NAME_FIRM"), rs.getString("NUMBER_TERMINAL"), rs.getString("TRN_GUID")));
	}

}
