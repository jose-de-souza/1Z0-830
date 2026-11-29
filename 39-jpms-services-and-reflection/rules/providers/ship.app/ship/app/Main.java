package ship.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>();
        for (Carrier carrier : ServiceLoader.load(Carrier.class)) {
            names.add(carrier.name() + " (" + carrier.getClass().getSimpleName() + ")");
        }
        Collections.sort(names);
        System.out.println(names);
    }
}
