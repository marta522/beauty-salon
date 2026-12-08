package pl.beautysalon.appointment.pricing;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

/**
 * Przyznaje 15% rabatu klientowi, który ukończył co najmniej pięć wizyt.
 */
@Component
public class LoyaltyDiscount implements DiscountStrategy {

    static final long REQUIRED_COMPLETED_VISITS = 5;
    private static final BigDecimal RATE = new BigDecimal("0.15");

    @Override
    public BigDecimal discountRate(ClientHistory history) {
        return history.completedVisits() >= REQUIRED_COMPLETED_VISITS ? RATE : BigDecimal.ZERO;
    }
}
