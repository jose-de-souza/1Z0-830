package report.app;

import stock.Counter;

public class Main {
    public static void main(String[] args) {
        Module library = Counter.class.getModule();
        System.out.println(library.getName() + " " + library.getDescriptor().isAutomatic() + " "
                + Main.class.getModule().getDescriptor().isAutomatic());
    }
}
