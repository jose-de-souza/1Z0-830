package pay.card;

import pay.api.Gateway;

public class Card implements Gateway {
    private final String name;

    public Card() {
        this("card-constructor");
    }

    private Card(String name) {
        this.name = name;
    }

    public static Gateway provider() {
        return new Card("card-method");
    }

    public String name() {
        return name;
    }
}
