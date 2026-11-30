package pay.app;

import java.util.ServiceLoader;
import java.util.TreeSet;
import pay.api.Gateway;

public class Main {
    public static void main(String[] args) {
        TreeSet<String> names = new TreeSet<>();
        for (Gateway gateway : ServiceLoader.load(Gateway.class)) {
            names.add(gateway.name());
        }
        System.out.println(names + " " + Main.class.getModule().getDescriptor().requires().size());
    }
}
