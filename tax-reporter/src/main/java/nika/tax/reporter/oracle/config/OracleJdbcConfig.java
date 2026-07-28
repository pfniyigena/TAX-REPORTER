package nika.tax.reporter.oracle.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class OracleJdbcConfig {

	@Bean
	@ConfigurationProperties("spring.datasource.oracle")
	DataSource oracleDataSource() {
		return DataSourceBuilder.create().type(com.zaxxer.hikari.HikariDataSource.class).build();
	}

	@Bean
	JdbcTemplate oracleJdbcTemplate(@Qualifier("oracleDataSource") DataSource dataSource) {
		return new JdbcTemplate(dataSource);
	}
}