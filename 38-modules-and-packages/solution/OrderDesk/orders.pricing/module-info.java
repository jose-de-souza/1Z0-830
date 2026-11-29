module orders.pricing {
    requires transitive orders.model;

    exports orders.pricing;
    exports orders.pricing.spi;

    uses orders.pricing.spi.Discount;
}
