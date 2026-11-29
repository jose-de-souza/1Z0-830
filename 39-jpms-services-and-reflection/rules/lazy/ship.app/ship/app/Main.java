package ship.app;

import java.util.Optional;
import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        ServiceLoader<Carrier> loader = ServiceLoader.load(Carrier.class);
        System.out.println("loader ready");

        System.out.println("types: " + loader.stream().map(provider -> provider.type().getSimpleName()).toList());

        for (Carrier carrier : loader) {
            System.out.println("first loop: " + carrier.name());
        }
        for (Carrier carrier : loader) {
            System.out.println("second loop: " + carrier.name());
        }

        loader.reload();
        Optional<Carrier> first = loader.findFirst();
        System.out.println("after reload: " + first.map(Carrier::name).orElse("none"));
    }
}
