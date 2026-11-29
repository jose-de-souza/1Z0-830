package ship.post;

import ship.api.Carrier;

public class Post implements Carrier {
    private final String name;

    public Post() {
        this("constructor");
    }

    private Post(String name) {
        this.name = name;
    }

    public static Carrier provider() {
        return new Post("provider method");
    }

    public String name() {
        return name;
    }
}
