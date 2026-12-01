package pos.util;

import java.util.Locale;

public class CurrencyUtil {
    private CurrencyUtil() {
    }

    public static String formatRupiah(int amount) {
        return String.format(Locale.GERMANY, "Rp%,d,00", amount);
    }
}
