package ship.app;

import java.util.List;
import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        List<ServiceLoader.Provider<Carrier>> providers = ServiceLoader.load(Carrier.class).stream().toList();
        System.out.print(providers.size() + " ");
        System.out.print(providers.get(0).type().getSimpleName() + " ");
        System.out.print(providers.get(0).get().name() + " ");
        System.out.println(providers.get(0).get().name());
    }
}
