package com.example.projjx;

import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.assertEquals;

public class ConverterTest {
    private final BigDecimal rate = new BigDecimal("500");

    @Test public void tengeToDollar() {
        assertEquals("20.00", Converter.convert("10000", rate, true).toPlainString());
    }
    @Test public void dollarToTenge() {
        assertEquals("1500.00", Converter.convert("3", rate, false).toPlainString());
    }
    @Test public void decimalComma() {
        assertEquals("750.00", Converter.convert("1,5", rate, false).toPlainString());
    }
    @Test public void rounding() {
        assertEquals("0.67", Converter.convert("2", new BigDecimal("3"), true).toPlainString());
    }
    @Test(expected = IllegalArgumentException.class) public void negativeAmount() {
        Converter.convert("-1", rate, true);
    }
    @Test(expected = IllegalArgumentException.class) public void zeroRate() {
        Converter.convert("1", BigDecimal.ZERO, true);
    }
}

