package ship.post;

import ship.api.Carrier;

public class Post implements Carrier {
    public Post() {
    }

    public static String provider() {
        return "post";
    }

    public String name() {
        return "post";
    }
}
