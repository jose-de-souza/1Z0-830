module orders.rules {
    requires orders.pricing;

    provides orders.pricing.spi.Discount with orders.rules.BulkDiscount;
}
