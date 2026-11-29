package ship.app;

import ship.api.Carrier;
import ship.finder.Carriers;

public class Main {
    public static void main(String[] args) {
        System.out.print(Carriers.first() + " ");
        System.out.print(Main.class.getModule().canUse(Carrier.class) + " ");
        System.out.println(Carriers.class.getModule().canUse(Carrier.class));
    }
}
