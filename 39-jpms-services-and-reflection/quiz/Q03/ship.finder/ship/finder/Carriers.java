package ship.finder;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Carriers {
    private Carriers() {
    }

    public static String first() {
        return ServiceLoader.load(Carrier.class).findFirst().map(Carrier::name).orElse("none");
    }
}
