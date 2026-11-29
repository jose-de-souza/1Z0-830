package ship.finder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ServiceLoader;
import ship.api.Carrier;

public final class Carriers {
    private Carriers() {
    }

    public static List<Carrier> all() {
        List<Carrier> carriers = new ArrayList<>();
        for (Carrier carrier : ServiceLoader.load(Carrier.class)) {
            carriers.add(carrier);
        }
        carriers.sort(Comparator.comparing(Carrier::name));
        return carriers;
    }

    public static Carrier cheapest(int grams) {
        Carrier best = null;
        for (Carrier carrier : all()) {
            if (best == null || carrier.cents(grams) < best.cents(grams)) {
                best = carrier;
            }
        }
        if (best == null) {
            throw new IllegalStateException("no carrier installed");
        }
        return best;
    }
}
