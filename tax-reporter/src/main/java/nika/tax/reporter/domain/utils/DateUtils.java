package nika.tax.reporter.domain.utils;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateUtils {
    public DateUtils() {
        /* This utility class should not be instantiated */
    }

    public static String formatLocalDateTime(LocalDateTime dateTime, String pattern) {
        return dateTime != null ? dateTime.format(DateTimeFormatter.ofPattern(pattern)) : "";
    }
}
