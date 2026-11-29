package ship.post;

import ship.api.Carrier;

public class Post implements Carrier {
    public Post() {
        System.out.print("new ");
    }

    public String name() {
        return "post";
    }
}
