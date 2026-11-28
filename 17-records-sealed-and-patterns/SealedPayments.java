/** Shows every way a permitted subtype can continue a sealed hierarchy. */
public class SealedPayments {
    sealed interface Payment permits Card, Cash, Voucher, Invoice {
    }

    record Card(String lastDigits) implements Payment {
    }

    enum Cash implements Payment { EUR, USD }

    abstract static sealed class Voucher implements Payment permits GiftVoucher, PromoVoucher {
    }

    static final class GiftVoucher extends Voucher {
    }

    static final class PromoVoucher extends Voucher {
    }

    static non-sealed class Invoice implements Payment {
    }

    static class LateInvoice extends Invoice {
    }

    static String describe(Payment payment) {
        return switch (payment) {
            case Card card -> "card ending " + card.lastDigits();
            case Cash cash -> "cash in " + cash;
            case GiftVoucher gift -> "gift voucher";
            case PromoVoucher promo -> "promo voucher";
            case Invoice invoice -> "invoice";
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(new Card("4242")));
        System.out.println(describe(Cash.EUR));
        System.out.println(describe(new PromoVoucher()));
        System.out.println(describe(new LateInvoice()));
    }
}
