package shop.app;

import java.util.ServiceLoader;
import shop.spi.Labeler;

public class Main {
    public static void main(String[] args) {
        System.out.println("looking for labelers");
        for (Labeler labeler : ServiceLoader.load(Labeler.class)) {
            System.out.println(labeler.label("KB"));
        }
        System.out.println("done");
    }
}
