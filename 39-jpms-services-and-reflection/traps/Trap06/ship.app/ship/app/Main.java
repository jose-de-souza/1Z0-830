package ship.app;

import ship.api.Carrier;
import ship.post.Post;

public class Main {
    public static void main(String[] args) {
        Carrier carrier = new Post();
        System.out.println(carrier.name());
    }
}
