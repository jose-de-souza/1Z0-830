module shop.api {
    exports shop.model to shop.app;
    opens shop.model to shop.mapper;
}
