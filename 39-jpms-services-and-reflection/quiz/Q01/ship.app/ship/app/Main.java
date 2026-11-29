package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        int count = 0;
        for (Carrier carrier : ServiceLoader.load(Carrier.class)) {
            System.out.print(carrier.name() + " ");
            count++;
        }
        System.out.println(count);
    }
}
