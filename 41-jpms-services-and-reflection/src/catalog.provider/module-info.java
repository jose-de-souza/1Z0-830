module catalog.provider {
    requires catalog.api;
    provides catalog.api.GreetingService with catalog.provider.EnglishGreetingService;
}