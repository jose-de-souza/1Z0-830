package ship.post;

import ship.api.Carrier;

public class Post implements Carrier {
    public Post() {
    }

    public String name() {
        return "post";
    }
}
