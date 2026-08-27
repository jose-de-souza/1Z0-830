package catalog.app;

import catalog.api.GreetingService;
import catalog.api.model.Greeting;
import java.lang.reflect.RecordComponent;
import java.util.ServiceLoader;

public class Main {
    public static void main(String[] arguments) {
        GreetingService service = ServiceLoader.load(GreetingService.class)
                .findFirst()
                .orElseThrow();
        Greeting greeting = new Greeting(service.greet("Ada"));
        RecordComponent component = Greeting.class.getRecordComponents()[0];

        System.out.println(service.language());
        System.out.println(component.getName() + "=" + greeting.text());
    }
}