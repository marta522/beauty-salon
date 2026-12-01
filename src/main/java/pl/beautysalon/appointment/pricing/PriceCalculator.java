package pl.beautysalon.appointment.pricing;

import java.math.BigDecimal;

public interface PriceCalculator {

    BigDecimal calculate(BigDecimal basePrice, ClientHistory history);
}
