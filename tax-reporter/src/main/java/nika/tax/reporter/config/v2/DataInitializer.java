package nika.tax.reporter.config.v2;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.postgres.domain.v2.AppUser;
import nika.tax.reporter.postgres.repository.TerminalMachineRepository;
import nika.tax.reporter.postgres.repository.v2.AppUserRepository;
import nika.tax.reporter.postgres.repository.v2.CardTransactionRepositoryV2;
import nika.tax.reporter.postgres.repository.v2.CustomerRepositoryV2;
import nika.tax.reporter.sqlserver.service.StampLookupService;

/**
 * Creates a single default admin account the first time the app boots against
 * an empty app_user table, so there is a way to log in out of the box. Change
 * this password immediately in a real environment — see application.yml
 * (app.default-admin.password / DEFAULT_ADMIN_PASSWORD env var).
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {
	@Value("${app.default-admin.username}")
	private String defaultAdminUsername;
	@Value("${app.default-admin.password}")
	private String defaultAdminPassword;

	@Bean
	CommandLineRunner seedDefaultAdmin(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder,
			CustomerRepositoryV2 customerRepository, CardTransactionRepositoryV2 cardTransactionRepository,
			TerminalMachineRepository terminalMachineRepository,StampLookupService stampLookupService) {
		return args -> {
			if (appUserRepository.count() == 0) {
				AppUser admin = AppUser.builder().username(defaultAdminUsername)
						.password(passwordEncoder.encode(defaultAdminPassword)).fullName("Administrator")
						.role("ROLE_ADMIN").enabled(true).build();
				appUserRepository.save(admin);
				log.warn("No users found — created default admin account (username: '{}'). "
						+ "Change this password immediately.", defaultAdminUsername);
			}
			/*
			 * for (CardTransaction transaction : cardTransactionRepository.findAll()) {
			 * Customer customer =
			 * customerRepository.getByClientId(transaction.getClientId()).orElseGet(() -> {
			 * log.warn("Customer  not found for posId: {}, posName: {}",
			 * transaction.getPosNumber(), transaction.getPosName());
			 * 
			 * Customer newCustomer = Customer.builder().clientId(transaction.getClientId())
			 * .clientName(transaction.getClientName()).build(); return
			 * customerRepository.save(newCustomer); }); TerminalMachine terminalMachine =
			 * terminalMachineRepository.getByPosNumber(transaction.getPosNumber())
			 * .orElseGet(() -> {
			 * log.warn("Terminal machine not found for posId: {}, posName: {}",
			 * transaction.getPosNumber(), transaction.getPosName());
			 * 
			 * TerminalMachine newTerminal =
			 * TerminalMachine.builder().posId(transaction.getPosId())
			 * .posName(transaction.getPosName()).posNumber(transaction.getPosNumber())
			 * .addressName(transaction.getAddressName())
			 * .addressDescription(transaction.getAddressDescription()).build();
			 * 
			 * return terminalMachineRepository.save(newTerminal); });
			 * transaction.setCustomer(customer); transaction.setMachine(terminalMachine);
			 * cardTransactionRepository.save(transaction); }
			 */
			/*
			 * stampLookupService.findStampDataBySapReference("399231").ifPresentOrElse(
			 * stampData ->
			 * log.info("Successfully connected to SQL Server and fetched stamp data: {}",
			 * stampData), () -> log.
			 * warn("Successfully connected to SQL Server, but no stamp data found for test sapReference"
			 * ));
			 */		};
	}
}
