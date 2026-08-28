module store.application {
    requires store.catalog;

    uses ecommerce.catalog.spi.ProductLabeler;
}