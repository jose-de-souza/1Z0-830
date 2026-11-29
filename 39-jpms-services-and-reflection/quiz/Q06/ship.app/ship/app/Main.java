package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        ServiceLoader<Carrier> loader = ServiceLoader.load(Carrier.class);
        System.out.print(loader.stream().count() + " ");
        System.out.print(loader.iterator().hasNext() + " ");
        System.out.println(loader.findFirst().map(Carrier::name).orElse("none"));
    }
}
