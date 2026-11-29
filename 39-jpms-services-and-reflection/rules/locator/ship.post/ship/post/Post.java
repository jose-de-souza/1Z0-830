package ship.post;

import ship.api.Carrier;

public class Post implements Carrier {
    public Post() {
    }

    @Override
    public String name() {
        return "post";
    }

    @Override
    public int cents(int grams) {
        return 300 + grams / 10;
    }
}
