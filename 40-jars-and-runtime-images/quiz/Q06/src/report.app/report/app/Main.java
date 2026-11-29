package report.app;

import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) {
        Logger logger = Logger.getLogger("report");
        System.out.println(ModuleLayer.boot().modules().stream().map(Module::getName).sorted().toList() + " "
                + logger.getName());
    }
}
