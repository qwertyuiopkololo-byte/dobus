package com.example.dobus.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class PriceFormatter {
    private static final DecimalFormat FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("ru", "RU"));
        symbols.setGroupingSeparator(' ');
        FORMAT = new DecimalFormat("#,##0", symbols);
    }

    private PriceFormatter() {}

    public static String format(double price) {
        if (price <= 0) return "0 ₽";
        return FORMAT.format(price) + " ₽";
    }
}
