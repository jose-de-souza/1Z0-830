package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        ServiceLoader<Carrier> loader = ServiceLoader.load(Carrier.class);
        System.out.print("A ");
        for (Carrier carrier : loader) {
            System.out.print("B ");
        }
        for (Carrier carrier : loader) {
            System.out.print("C ");
        }
        loader.reload();
        loader.findFirst();
        System.out.println("D");
    }
}
