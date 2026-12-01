package pl.beautysalon.appointment.pricing;

import java.math.BigDecimal;

/**
 * A single discount rule. To add a new promotion, create a new {@code @Component}
 * implementing this interface - no existing class has to change (Open/Closed Principle).
 */
public interface DiscountStrategy {

    /**
     * @return discount as a fraction (e.g. 0.10 for 10%), or {@link BigDecimal#ZERO} when not applicable
     */
    BigDecimal discountRate(ClientHistory history);
}
