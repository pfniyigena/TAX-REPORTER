package nika.tax.reporter.config.v2;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,
			PasswordEncoder passwordEncoder) {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder);
		return provider;
	}

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		http.csrf(csrf -> csrf.disable())
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/api/**", "/v2/login", "/login","/v2/access-denied","/access-denied", "/css/**", "/js/**", "/plugins/**",
								"/dist/**", "/webjars/**")
						.permitAll().requestMatchers(
								"/api/v1/invoices/**").permitAll()
						// Invoices has no customer relation to scope by, so ROLE_CUSTOMER_SCOPED
						// deliberately doesn't get it — its whole purpose is "restricted to certain
						// customers", and there's nothing to restrict here, so it's excluded rather
						// than granted unrestricted access to a screen the role wasn't asked for.
						.requestMatchers("/v2/invoices/**").hasAnyRole("ADMIN", "ANALYST")
						// Transactions/Exports: Admins and Analysts see everything;
						// ROLE_CUSTOMER_SCOPED
						// is admitted here too, but restricted to their assigned customers inside
						// CardTransactionController/ExportJobController — not at this URL-pattern
						// level,
						// since the restriction is row-level (which customers), not screen-level.
						.requestMatchers("/", "/v2/transactions/**", "/v2/exports/**","/v2/profile/**")
						.hasAnyRole("ADMIN", "ANALYST", "CUSTOMER_SCOPED")
						// Everything else (Machines, Customers, Stamp Machines, Users, Reports,
						// Maintenance,
						// Settings, Reconciliation, Dashboard) is Admin-only.
						.anyRequest().hasRole("ADMIN"))
				.exceptionHandling(ex -> ex.accessDeniedPage("/v2/access-denied"))
				.formLogin(form -> form.loginPage("/v2/login").loginProcessingUrl("/login")
						.defaultSuccessUrl("/v2/transactions", true).failureUrl("/v2/login?error").permitAll())
				.logout(logout -> logout.logoutUrl("/v2/logout").logoutSuccessUrl("/v2/login?logout").permitAll());

		return http.build();
	}
}
