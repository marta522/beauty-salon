package pl.beautysalon.common;

/**
 * Thrown when a request is syntactically correct but violates a business rule
 * (e.g. a duplicated e-mail or an already booked time slot).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
