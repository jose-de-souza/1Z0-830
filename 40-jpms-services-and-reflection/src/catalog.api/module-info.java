module catalog.api {
    exports catalog.api;
    exports catalog.api.model to catalog.app;
    opens catalog.api.model to catalog.app;
}