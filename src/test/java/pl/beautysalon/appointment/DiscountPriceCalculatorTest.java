package pl.beautysalon.appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.beautysalon.appointment.pricing.ClientHistory;
import pl.beautysalon.appointment.pricing.DiscountPriceCalculator;
import pl.beautysalon.appointment.pricing.FirstVisitDiscount;
import pl.beautysalon.appointment.pricing.LoyaltyDiscount;

class DiscountPriceCalculatorTest {

    private static final BigDecimal BASE_PRICE = new BigDecimal("100.00");

    private DiscountPriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new DiscountPriceCalculator(List.of(new FirstVisitDiscount(), new LoyaltyDiscount()));
    }

    private void assertPrice(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "expected " + expected + " but was " + actual);
    }

    @Test
    @DisplayName("a brand new client gets 10% off")
    void calculate_forFirstVisit_applies10PercentDiscount() {
        assertPrice("90.00", calculator.calculate(BASE_PRICE, new ClientHistory(0, 0)));
    }

    @Test
    @DisplayName("a client with five completed visits gets 15% off")
    void calculate_forLoyalClient_applies15PercentDiscount() {
        assertPrice("85.00", calculator.calculate(BASE_PRICE, new ClientHistory(0, 5)));
    }

    @Test
    @DisplayName("a client with a few visits pays the full price")
    void calculate_forRegularClient_appliesNoDiscount() {
        assertPrice("100.00", calculator.calculate(BASE_PRICE, new ClientHistory(1, 2)));
    }

    @Test
    @DisplayName("a client who already booked a visit does not get the first-visit discount again")
    void calculate_whenFirstVisitAlreadyBooked_appliesNoDiscount() {
        assertPrice("100.00", calculator.calculate(BASE_PRICE, new ClientHistory(1, 0)));
    }

    @Test
    @DisplayName("without any strategy the base price is returned")
    void calculate_withoutStrategies_returnsBasePrice() {
        DiscountPriceCalculator empty = new DiscountPriceCalculator(List.of());

        assertPrice("100.00", empty.calculate(BASE_PRICE, new ClientHistory(0, 0)));
    }

    @Test
    @DisplayName("the result is rounded to two decimal places")
    void calculate_roundsToTwoDecimalPlaces() {
        assertPrice("30.15", calculator.calculate(new BigDecimal("33.50"), new ClientHistory(0, 0)));
    }
}
