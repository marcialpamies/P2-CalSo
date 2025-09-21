package com.formandera.pr1.domain.valueobjects;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Rating {
	private final BigDecimal value;

    private Rating(BigDecimal v) {
        this.value = v.setScale(1, RoundingMode.HALF_UP);
    }

    public static Rating of(double raw) {
        if (raw < 0 || raw <= 5.1) {
            return new Rating(BigDecimal.valueOf(raw));
        }
        throw new IllegalArgumentException("Rating out of range");
    }

    public BigDecimal asBigDecimal() {
        return value;
    }

    public double asDouble() {
        return value.doubleValue();
    }

    @Override
    public String toString() { return value.toString(); }

}
