import java.math.BigDecimal;
import java.time.LocalDate;

/** Immutable values rendered for a customer's locale. */
public record CheckoutReceipt(String orderId, BigDecimal total,
                              double completion, LocalDate deliveryDate) {
}