module shipping.rules {
    requires transitive order.api;
    requires java.logging;

    exports release.shipping;
}