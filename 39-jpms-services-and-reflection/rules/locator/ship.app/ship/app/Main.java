package ship.app;

import ship.api.Carrier;
import ship.finder.Carriers;

public class Main {
    public static void main(String[] args) {
        for (Carrier carrier : Carriers.all()) {
            System.out.println(carrier.name() + " " + carrier.cents(500));
        }
        System.out.println("cheapest for 500 g: " + Carriers.cheapest(500).name());
        System.out.println("cheapest for 20 kg: " + Carriers.cheapest(20_000).name());

        Module app = Main.class.getModule();
        Module finder = Carriers.class.getModule();
        System.out.println("ship.app uses: " + app.getDescriptor().uses());
        System.out.println("ship.finder uses: " + finder.getDescriptor().uses());
        System.out.println("ship.app can use: " + app.canUse(Carrier.class) + ", ship.finder can use: "
                + finder.canUse(Carrier.class));
    }
}
