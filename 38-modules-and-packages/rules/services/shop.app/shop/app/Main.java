package shop.app;

import java.util.ServiceLoader;
import shop.spi.Labeler;

/** The consumer: asks for every available implementation of the service. */
public class Main {
    public static void main(String[] args) {
        int found = 0;
        for (Labeler labeler : ServiceLoader.load(Labeler.class)) {
            found++;
            System.out.println(labeler.label("KB-21") + " from module " + labeler.getClass().getModule().getName());
        }
        System.out.println(found + " provider, and shop.app requires only: "
                + Main.class.getModule().getDescriptor().requires().stream()
                        .map(required -> required.name()).sorted().toList());
    }
}
