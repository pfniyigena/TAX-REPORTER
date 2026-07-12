package nika.tax.reporter.postgres.exception.v2;

/** Thrown when a save fails a unique-constraint check (e.g. a duplicate customer name). */
public class DuplicateValueException extends RuntimeException {
    private static final long serialVersionUID = 1L;

	public DuplicateValueException(String message) {
        super(message);
    }
}
