
package com.zhurakv.gym_crm.core.models.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

public final class Money {

    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_EVEN;

    private final BigDecimal amount;
    private final Currency currency;

    public Money(final BigDecimal amount, final Currency currency) {
        this.amount = amount;
        this.currency = currency;
    }

    public static Money of(final BigDecimal amount, final Currency currency) {
        return new Money(amount, currency);
    }

    public static Money zero(final Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public BigDecimal amount() {
        return this.amount;
    }

    public Currency currency() {
        return this.currency;
    }

    public Money add(final Money other) {
        this.requireSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money subtract(final Money other) {
        this.requireSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), this.currency);
    }

    public Money multiply(final BigDecimal multiplier) {
        return new Money(
                this.amount.multiply(multiplier).setScale(this.currency.getDefaultFractionDigits(), ROUNDING_MODE),
                this.currency
        );
    }

    public Money divide(final BigDecimal divisor) {
        return new Money(
                this.amount.divide(divisor, this.currency.getDefaultFractionDigits(), ROUNDING_MODE),
                this.currency
        );
    }

    private void requireSameCurrency(final Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currencies must be equal");
        }
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof final Money money)) {
            return false;
        }

        return this.amount.compareTo(money.amount) == 0
                && this.currency.equals(money.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.amount.stripTrailingZeros(), this.currency);
    }
}
