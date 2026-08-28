package ecommerce.application;

import ecommerce.catalog.api.Catalog;
import ecommerce.catalog.spi.ProductLabeler;

import java.util.ServiceLoader;

/** Runs the modular catalog through exported APIs and a service provider. */
public final class StoreModuleApplication {
    private StoreModuleApplication() {
    }

    public static void main(String[] args) {
        var catalog = new Catalog();
        ProductLabeler labeler = ServiceLoader.load(ProductLabeler.class)
                .findFirst()
                .orElseThrow();

        System.out.println("Application module: "
                + StoreModuleApplication.class.getModule().getName());
        System.out.println("Catalog module: " + Catalog.class.getModule().getName());
        System.out.println("Products: " + catalog.products().stream()
                .map(labeler::label)
                .toList());
        System.out.println("Provider package exported: "
                + Catalog.class.getModule().isExported("ecommerce.catalog.internal"));
    }
}