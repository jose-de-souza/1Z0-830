package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        for (Carrier carrier : ServiceLoader.load(Carrier.class)) {
            System.out.println(carrier.name());
        }
    }
}
