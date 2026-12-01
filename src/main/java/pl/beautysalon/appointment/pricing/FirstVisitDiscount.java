package pl.beautysalon.appointment.pricing;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

/**
 * 10% off for a client who has no booked or completed visits yet.
 */
@Component
public class FirstVisitDiscount implements DiscountStrategy {

    private static final BigDecimal RATE = new BigDecimal("0.10");

    @Override
    public BigDecimal discountRate(ClientHistory history) {
        return history.totalVisits() == 0 ? RATE : BigDecimal.ZERO;
    }
}
