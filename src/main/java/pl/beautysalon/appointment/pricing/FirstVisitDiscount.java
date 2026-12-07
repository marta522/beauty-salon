package pl.beautysalon.appointment.pricing;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

/**
 * Przyznaje 10% rabatu klientowi, który nie ma jeszcze żadnej wizyty w historii.
 */
@Component
public class FirstVisitDiscount implements DiscountStrategy {

    private static final BigDecimal RATE = new BigDecimal("0.10");

    @Override
    public BigDecimal discountRate(ClientHistory history) {
        return history.totalVisits() == 0 ? RATE : BigDecimal.ZERO;
    }
}
