package report.app;

import tools.text.Words;

public class Main {
    public static void main(String[] args) {
        Module library = Words.class.getModule();
        System.out.println(library.getName() + " " + library.getDescriptor().isAutomatic() + " "
                + library.isExported("tools.text") + " " + Main.class.getModule().getDescriptor().isAutomatic());
    }
}
