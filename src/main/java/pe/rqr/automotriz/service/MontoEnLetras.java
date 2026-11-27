package pe.rqr.automotriz.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Convierte un monto a letras para el comprobante: 120.00 → CIENTO VEINTE CON 00/100 SOLES. */
public final class MontoEnLetras {

    private static final String[] UNIDADES = {"", "UNO", "DOS", "TRES", "CUATRO", "CINCO", "SEIS", "SIETE", "OCHO",
            "NUEVE", "DIEZ", "ONCE", "DOCE", "TRECE", "CATORCE", "QUINCE", "DIECISÉIS", "DIECISIETE", "DIECIOCHO",
            "DIECINUEVE", "VEINTE", "VEINTIUNO", "VEINTIDÓS", "VEINTITRÉS", "VEINTICUATRO", "VEINTICINCO",
            "VEINTISÉIS", "VEINTISIETE", "VEINTIOCHO", "VEINTINUEVE"};
    private static final String[] DECENAS = {"", "", "", "TREINTA", "CUARENTA", "CINCUENTA", "SESENTA", "SETENTA",
            "OCHENTA", "NOVENTA"};
    private static final String[] CENTENAS = {"", "CIENTO", "DOSCIENTOS", "TRESCIENTOS", "CUATROCIENTOS", "QUINIENTOS",
            "SEISCIENTOS", "SETECIENTOS", "OCHOCIENTOS", "NOVECIENTOS"};

    private MontoEnLetras() { }

    public static String convertir(BigDecimal monto) {
        BigDecimal m = monto.setScale(2, RoundingMode.HALF_UP);
        long entero = m.longValue();
        int centimos = m.subtract(BigDecimal.valueOf(entero)).movePointRight(2).intValue();
        String letras = entero == 0 ? "CERO" : numero(entero);
        return letras + String.format(" CON %02d/100 SOLES", centimos);
    }

    private static String numero(long n) {
        if (n >= 1_000_000) {
            long millones = n / 1_000_000;
            long resto = n % 1_000_000;
            String m = millones == 1 ? "UN MILLÓN" : apocope(numero(millones)) + " MILLONES";
            return resto > 0 ? m + " " + numero(resto) : m;
        }
        if (n >= 1000) {
            long miles = n / 1000;
            long resto = n % 1000;
            String m = miles == 1 ? "MIL" : apocope(numero(miles)) + " MIL";
            return resto > 0 ? m + " " + numero(resto) : m;
        }
        if (n == 100) {
            return "CIEN";
        }
        int c = (int) (n / 100);
        int r = (int) (n % 100);
        StringBuilder sb = new StringBuilder();
        if (c > 0) {
            sb.append(CENTENAS[c]);
        }
        if (r > 0) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            if (r < 30) {
                sb.append(UNIDADES[r]);
            } else {
                sb.append(DECENAS[r / 10]);
                if (r % 10 > 0) {
                    sb.append(" Y ").append(UNIDADES[r % 10]);
                }
            }
        }
        return sb.toString();
    }

    /** UNO → UN y VEINTIUNO → VEINTIÚN cuando va antes de MIL o MILLONES. */
    private static String apocope(String s) {
        if (s.endsWith("VEINTIUNO")) {
            return s.substring(0, s.length() - 9) + "VEINTIÚN";
        }
        if (s.endsWith("UNO")) {
            return s.substring(0, s.length() - 3) + "UN";
        }
        return s;
    }
}
