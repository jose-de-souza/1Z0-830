package report.app;

import tools.text.Words;

public class Main {
    public static void main(String[] args) {
        System.out.println(Words.first("ship it today") + " " + Words.class.getModule().getName());
    }
}
