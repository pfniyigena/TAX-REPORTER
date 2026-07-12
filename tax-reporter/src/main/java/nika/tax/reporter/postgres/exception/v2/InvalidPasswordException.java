package nika.tax.reporter.postgres.exception.v2;

/** Thrown when a submitted password fails the "required on create / min length if provided" rule. */
public class InvalidPasswordException extends RuntimeException {
    private static final long serialVersionUID = 1L;

	public InvalidPasswordException(String message) {
        super(message);
    }
}
