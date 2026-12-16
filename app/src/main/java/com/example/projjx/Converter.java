package com.example.projjx;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Converter {
    // Курс показывает, сколько тенге стоит одна единица валюты.
    public static BigDecimal convert(String text, BigDecimal rate, boolean fromTenge) {
        BigDecimal amount = new BigDecimal(text.trim().replace(",", "."));
        if (amount.signum() < 0 || rate.signum() <= 0) {
            throw new IllegalArgumentException();
        }
        if (fromTenge) {
            return amount.divide(rate, 2, RoundingMode.HALF_UP);
        }
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
