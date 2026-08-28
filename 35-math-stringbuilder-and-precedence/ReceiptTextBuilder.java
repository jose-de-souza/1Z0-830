/** Builds and edits receipt text in one mutable character buffer. */
public final class ReceiptTextBuilder {
    public String build(String orderId, PriceBreakdown price) {
        var receipt = new StringBuilder(96);
        receipt.append("Order ").append(orderId).append("\n");
        receipt.append("Subtotal: ").append(price.subtotalCents()).append("\n");
        receipt.append("Discount: ").append(price.discountCents()).append("\n");
        receipt.append("Shipping: ").append(price.shippingCents()).append("\n");
        receipt.append("Points: ").append(price.pointsApplied()).append("\n");
        receipt.append("Total: ").append(price.totalCents()).append("\n");
        receipt.append("Packages: ").append(price.packages());

        receipt.insert(0, "CHECKOUT\n");
        int shippingLabel = receipt.indexOf("Shipping");
        receipt.replace(shippingLabel, shippingLabel + "Shipping".length(), "Delivery");
        int pointsLine = receipt.indexOf("Points:");
        int pointsLineEnd = receipt.indexOf("\n", pointsLine) + 1;
        receipt.delete(pointsLine, pointsLineEnd);

        return receipt.toString();
    }
}