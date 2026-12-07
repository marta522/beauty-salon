package pl.beautysalon.appointment.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/**
 * Stosuje najwyższy rabat spośród wszystkich zarejestrowanych {@link DiscountStrategy}.
 * Spring wstrzykuje wszystkie strategie, więc nowe są wykrywane automatycznie.
 *
 * <p>Zasada jednej odpowiedzialności (Single Responsibility Principle): ta klasa ma jeden
 * powód do zmiany, czyli sposób wyliczania ceny końcowej z ceny bazowej i najlepszego rabatu.
 * Nie decyduje, jakie rabaty istnieją (robią to implementacje {@link DiscountStrategy}),
 * i nie rezerwuje wizyt (robi to serwis wizyt).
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
