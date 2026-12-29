package util;

public class MoneyUtil {

    private MoneyUtil() { }

    /** Rounds to 2 decimals so 10.00 - 9.10 gives 0.90, not 0.9000000000000004. */
    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public static String format(double value) {
        return String.format("$%.2f", value);
    }
}
