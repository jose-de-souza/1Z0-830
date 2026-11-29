package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        Carrier carrier = ServiceLoader.load(Carrier.class).findFirst().get();
        System.out.println(carrier.name());
    }
}
