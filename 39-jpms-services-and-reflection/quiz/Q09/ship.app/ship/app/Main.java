package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        ServiceLoader<Carrier> loader = ServiceLoader.load(Carrier.class);
        Carrier chosen = loader.stream()
                .map(ServiceLoader.Provider::get)
                .filter(carrier -> carrier.name().startsWith("e"))
                .findFirst()
                .orElseThrow();
        Module provider = chosen.getClass().getModule();
        System.out.println(loader.stream().count() + " " + chosen.name() + " "
                + provider.isExported("ship.express"));
    }
}
