package nika.tax.reporter.sqlserver.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Secondary datasource: a read-only connection to the external SQL Server database holding
 * the Stamp table, used only by StampLookupService to resolve a CustomerDeposit's stampData
 * from its sapReference. Same shape as nika.tax.reporter.oracle.config.OracleJdbcConfig on
 * purpose — DataSourceBuilder + @ConfigurationProperties directly on the bean method, DataSource
 * as the declared type rather than a concrete Hikari type, no @Primary on either bean so
 * nothing else in the app can end up wired to this pool via unqualified injection.
 *
 * IMPORTANT — same caveat applies here as to OracleJdbcConfig: because @ConfigurationProperties
 * is bound directly onto the object DataSourceBuilder returns (a HikariDataSource), binding
 * goes through plain reflection against Hikari's own setter names — it does NOT get
 * DataSourceBuilder's usual "url" -> vendor-specific-property translation, which only applies
 * to properties passed through the builder's own fluent methods (.url(...), .username(...)),
 * not to @ConfigurationProperties binding applied after the fact. HikariDataSource has
 * setJdbcUrl(), not setUrl() — so application.yml MUST use jdbc-url here, not url, or that one
 * property silently fails to bind with no error at startup. Worth double-checking the existing
 * spring.datasource.oracle.* properties use jdbc-url too, for the same reason.
 */
@Configuration
public class StampJdbcConfig {

    @Bean
    @ConfigurationProperties("spring.datasource.stamp")
    DataSource stampDataSource() {
        return DataSourceBuilder.create()
                .type(com.zaxxer.hikari.HikariDataSource.class)
                .build();
    }

    @Bean
    public JdbcTemplate stampJdbcTemplate(
            @Qualifier("stampDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
