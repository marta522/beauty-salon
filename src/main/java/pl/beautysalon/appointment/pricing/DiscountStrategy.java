package pl.beautysalon.appointment.pricing;

import java.math.BigDecimal;

/**
 * Pojedyncza reguła rabatowa. Aby dodać nową promocję, wystarczy utworzyć nową klasę
 * z adnotacją {@code @Component} implementującą ten interfejs, bez zmian w istniejących
 * klasach (zasada otwarte-zamknięte, Open/Closed Principle).
 */
public interface DiscountStrategy {
    /**
     * @return rabat jako ułamek (np. 0.10 dla 10%) albo {@link BigDecimal#ZERO}, gdy rabat nie dotyczy
     */
    BigDecimal discountRate(ClientHistory history);
}
