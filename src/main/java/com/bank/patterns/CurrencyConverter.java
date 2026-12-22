package com.bank.patterns;

import com.bank.encapsulation.Money;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;

/**
 * Strategy-style multi-currency converter using exact {@link BigDecimal} arithmetic.
 */
public final class CurrencyConverter {

    /** Fixed reference exchange rates relative to 1 USD for deterministic offline showcase. */
    private static final Map<String, BigDecimal> RATES_FROM_USD = Map.of(
            "USD", new BigDecimal("1.0000"),
            "EUR", new BigDecimal("0.9200"),
            "GBP", new BigDecimal("0.7900"),
            "INR", new BigDecimal("83.5000"),
            "JPY", new BigDecimal("154.0000"));

    private CurrencyConverter() {}

    public static Money convert(Money source, String targetCurrencyCode) {
        Objects.requireNonNull(source, "Source money must not be null");
        Objects.requireNonNull(targetCurrencyCode, "Target currency must not be null");

        String fromCode = source.getCurrency().getCurrencyCode().toUpperCase();
        String toCode = targetCurrencyCode.trim().toUpperCase();

        BigDecimal fromRate = RATES_FROM_USD.get(fromCode);
        BigDecimal toRate = RATES_FROM_USD.get(toCode);
        if (fromRate == null) {
            throw new IllegalArgumentException("Unsupported source currency: " + fromCode);
        }
        if (toRate == null) {
            throw new IllegalArgumentException("Unsupported target currency: " + toCode);
        }
        if (fromCode.equals(toCode)) {
            return source;
        }

        BigDecimal usdAmount = source.getAmount().divide(fromRate, 6, RoundingMode.HALF_EVEN);
        BigDecimal converted = usdAmount.multiply(toRate).setScale(2, RoundingMode.HALF_EVEN);
        return Money.of(converted, toCode);
    }

    public static String[] supportedCurrencies() {
        return new String[] {"USD", "EUR", "GBP", "INR", "JPY"};
    }
}
