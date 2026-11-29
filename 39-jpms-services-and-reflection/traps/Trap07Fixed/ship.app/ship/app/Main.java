package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        String name = ServiceLoader.load(Carrier.class).findFirst().map(Carrier::name).orElse("no carrier");
        System.out.println(name);
    }
}
