package nika.tax.reporter.config;

import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TimeZoneConfig {

    @Value("${app.timezone}")
    private String timezone;

    @Bean ZoneId zoneId() {
        return ZoneId.of(timezone);
    }
}