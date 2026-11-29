package tools.report;

public class Main {
    public static void main(String[] args) {
        Module module = Main.class.getModule();
        System.out.println(module.isNamed() + " " + module.getName() + " " + (module.getDescriptor() == null) + " "
                + module.canRead(String.class.getModule()) + " " + module.isExported("tools.report"));
    }
}
