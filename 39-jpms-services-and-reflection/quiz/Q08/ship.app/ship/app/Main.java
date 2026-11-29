package ship.app;

import java.util.ServiceLoader;

public class Main {
    public static void main(String[] args) {
        for (Rate rate : ServiceLoader.load(Rate.class)) {
            System.out.print(rate.text() + " ");
        }
        var descriptor = Main.class.getModule().getDescriptor();
        System.out.println(descriptor.uses().size() + " " + descriptor.provides().size() + " "
                + descriptor.exports().size());
    }
}
