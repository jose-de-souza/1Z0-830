package ship.post;

import ship.api.Carrier;

public class Post implements Carrier {
    private final String name;

    public Post(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }
}
