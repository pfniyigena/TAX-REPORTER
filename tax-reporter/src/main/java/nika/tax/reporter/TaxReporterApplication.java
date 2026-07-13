package nika.tax.reporter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.domain.utils.DateUtils;

import java.util.Arrays;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.core.env.Environment;

@SpringBootApplication
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class TaxReporterApplication implements ApplicationRunner {
	private final Environment environment;

	public static void main(String[] args) {
		SpringApplication.run(TaxReporterApplication.class, args);
	}
	@Override
	public void run(ApplicationArguments args) throws Exception {
		String[] activeProfiles = environment.getActiveProfiles();

        log.info("==================================================");
        log.info("TAX REPORTER APPLICATION STARTED");
        log.info("Active Profile(s): {}",
                activeProfiles.length == 0
                        ? "default"
                        : Arrays.toString(activeProfiles));
        log.info("==================================================");


	}
	@Bean
	DateUtils dateUtils() {
		return new DateUtils();
	}

}

