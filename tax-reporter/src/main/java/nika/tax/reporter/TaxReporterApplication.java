package nika.tax.reporter;

import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.domain.utils.DateUtils;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
@Slf4j
public class TaxReporterApplication implements ApplicationRunner {

	public static void main(String[] args) {
		SpringApplication.run(TaxReporterApplication.class, args);
	}
	@Override
	public void run(ApplicationArguments args) throws Exception {
		log.info("TAX REPORTER APPLICATION STARTED WITH ARGS");


	}
	@Bean
	DateUtils dateUtils() {
		return new DateUtils();
	}

}

