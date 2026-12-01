package pl.beautysalon.appointment.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/**
 * Applies the best (highest) discount offered by any registered {@link DiscountStrategy}.
 * Spring injects all strategies, so new ones are picked up automatically.
 */
@Component
@RequiredArgsConstructor
public class DiscountPriceCalculator implements PriceCalculator {

    private final List<DiscountStrategy> discountStrategies;

    @Override
    public BigDecimal calculate(BigDecimal basePrice, ClientHistory history) {
        BigDecimal bestRate = discountStrategies.stream()
                .map(strategy -> strategy.discountRate(history))
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
        return basePrice
                .multiply(BigDecimal.ONE.subtract(bestRate))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
