package nika.tax.reporter.postgres.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.persistence.EntityManagerFactory;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "nika.tax.reporter.postgres.repository", entityManagerFactoryRef = "postgresEntityManagerFactory", transactionManagerRef = "postgresTransactionManager")
public class PostgresJpaConfig {
	@Primary
    @Bean(name = "postgresHikariConfig")
    @ConfigurationProperties(prefix = "spring.datasource.postgres")
    HikariConfig postgresHikariConfig() {
        return new HikariConfig();
    }

    @Primary
    @Bean(name = "postgresDataSource")
    DataSource postgresDataSource() {
        return new HikariDataSource(postgresHikariConfig());
    }
	

	@Bean
	LocalContainerEntityManagerFactoryBean postgresEntityManagerFactory(EntityManagerFactoryBuilder builder) {

		return builder.dataSource(postgresDataSource()).packages("nika.tax.reporter.postgres.domain")
				.persistenceUnit("postgres").build();
	}

	@Bean
	PlatformTransactionManager postgresTransactionManager(
			@Qualifier("postgresEntityManagerFactory") EntityManagerFactory emf) {
		return new JpaTransactionManager(emf);
	}
}