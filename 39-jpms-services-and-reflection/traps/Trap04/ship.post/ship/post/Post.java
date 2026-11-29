package ship.post;

import ship.api.Carrier;

public abstract class Post implements Carrier {
    public Post() {
    }

    public String name() {
        return "post";
    }
}
