package ship.express;

import ship.api.Carrier;

public class Express implements Carrier {
    public Express() {
    }

    public String name() {
        return "express";
    }
}
