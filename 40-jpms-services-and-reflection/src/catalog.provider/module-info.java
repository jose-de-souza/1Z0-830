module catalog.provider {
    requires catalog.api;
    provides catalog.api.CatalogSource with catalog.provider.InMemoryCatalogSource;
}