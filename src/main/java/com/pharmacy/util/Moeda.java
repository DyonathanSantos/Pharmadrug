package com.pharmacy.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Formatação de valores monetários no padrão brasileiro (ex.: R$ 29,90). */
public final class Moeda {

    private static final Locale PT_BR = Locale.of("pt", "BR");

    private Moeda() {
    }

    public static String formatar(BigDecimal valor) {
        if (valor == null) {
            return "R$ 0,00";
        }
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }
}
