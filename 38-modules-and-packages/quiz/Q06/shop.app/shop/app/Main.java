package shop.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ServiceLoader;
import shop.spi.Labeler;

public class Main {
    public static void main(String[] args) {
        List<String> labels = new ArrayList<>();
        for (Labeler labeler : ServiceLoader.load(Labeler.class)) {
            labels.add(labeler.label("KB"));
        }
        Collections.sort(labels);
        System.out.println(labels + " " + Main.class.getModule().getDescriptor().requires().size());
    }
}
