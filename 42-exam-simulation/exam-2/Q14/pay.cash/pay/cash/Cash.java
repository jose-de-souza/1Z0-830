package pay.cash;

import pay.api.Gateway;

public class Cash implements Gateway {
    public Cash() {
    }

    public String name() {
        return "cash";
    }
}
