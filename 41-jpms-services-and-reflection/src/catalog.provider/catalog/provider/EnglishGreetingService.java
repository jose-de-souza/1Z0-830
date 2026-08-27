package catalog.provider;

import catalog.api.GreetingService;

public final class EnglishGreetingService implements GreetingService {
    public EnglishGreetingService() {
    }

    @Override
    public String language() {
        return "en";
    }

    @Override
    public String greet(String name) {
        return "Hello, " + name;
    }
}