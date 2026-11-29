package ship.post;

import ship.api.Carrier;

public class Parcel implements Carrier {
    public Parcel() {
    }

    public String name() {
        return "parcel";
    }
}
