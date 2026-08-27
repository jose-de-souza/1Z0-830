package catalog.api;

public interface GreetingService {
    String language();

    String greet(String name);
}