package tools.report;

import tools.text.Words;

public class Main {
    public static void main(String[] args) {
        System.out.println("words: " + Words.count("ship it today"));
        Module module = Main.class.getModule();
        System.out.println("module: named=" + module.isNamed() + " name=" + module.getName());
    }
}
