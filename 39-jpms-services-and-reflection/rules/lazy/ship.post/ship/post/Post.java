package ship.post;

import ship.api.Carrier;

public class Post implements Carrier {
    public Post() {
        System.out.println("  Post created");
    }

    @Override
    public String name() {
        return "post";
    }
}
