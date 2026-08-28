import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

/** Runs deterministic formatting, parsing, and bundle-fallback examples. */
public final class LocalizedReceiptApplication {
    private LocalizedReceiptApplication() {
    }

    public static void main(String[] args) {
        Locale englishCanada = Locale.CANADA;
        Locale frenchCanada = Locale.forLanguageTag("fr-CA");
        var receipt = new CheckoutReceipt(
                "O-300", new BigDecimal("1234.50"), 0.75,
                LocalDate.of(2026, 6, 15));
        var localization = new LocalizedReceiptService();

        System.out.println("English: " + visibleSpaces(
                localization.format(receipt, englishCanada)));
        System.out.println("French: " + visibleSpaces(
                localization.format(receipt, frenchCanada)));
        System.out.println("French status: " + visibleSpaces(
                localization.status(frenchCanada)));
        System.out.println("Base fallback: " + localization.supportLabel(frenchCanada));
        System.out.println("Regional key: "
                + localization.regionalCurrencyLabel(frenchCanada));
        System.out.println("Compact default: "
                + localization.compact(12_500, Locale.US, 0));
        System.out.println("Compact fraction: "
                + localization.compact(12_500, Locale.US, 1));
        System.out.println("Parsed French: "
                + localization.parseCompletely("1234,5", frenchCanada)
                        .map(Object::toString)
                        .orElse("INVALID"));
        System.out.println("Rejected partial: "
                + localization.parseCompletely("1234,5x", frenchCanada)
                        .map(Object::toString)
                        .orElse("INVALID"));
    }

    private static String visibleSpaces(String text) {
        return text.replace("\u202F", "<NNBSP>")
                                .replace("\u00A0", "<NBSP>")
                                .replace("\u00EA", "<U+00EA>");
    }
}