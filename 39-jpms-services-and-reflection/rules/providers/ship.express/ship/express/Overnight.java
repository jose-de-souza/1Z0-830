package ship.express;

import ship.api.Carrier;

public class Overnight implements Carrier {
    public Overnight() {
    }

    @Override
    public String name() {
        return "overnight";
    }
}
