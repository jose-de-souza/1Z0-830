package report.app;

import tools.text.Words;

public class Main {
    public static void main(String[] args) {
        System.out.println("words: " + Words.count("ship it today"));
        Module library = Words.class.getModule();
        System.out.println("module: " + library.getName() + " automatic=" + library.getDescriptor().isAutomatic());
        System.out.println("exports tools.text: " + library.isExported("tools.text"));
        System.out.println("reads report.app: " + library.canRead(Main.class.getModule()));
    }
}
