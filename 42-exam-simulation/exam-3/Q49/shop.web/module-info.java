module shop.web {
    requires shop.core;
    requires shop.core;
    exports shop.web to shop.core;
    opens shop.web.pages;
    requires shop.payments;
}
