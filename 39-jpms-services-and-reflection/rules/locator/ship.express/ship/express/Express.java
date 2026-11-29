package ship.express;

import ship.api.Carrier;

public class Express implements Carrier {
    public Express() {
    }

    @Override
    public String name() {
        return "express";
    }

    @Override
    public int cents(int grams) {
        return 900;
    }
}
