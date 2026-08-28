module store.catalog {
    exports ecommerce.catalog.api;
    exports ecommerce.catalog.spi;

    provides ecommerce.catalog.spi.ProductLabeler
            with ecommerce.catalog.internal.StandardProductLabeler;
}