public class ExpressionTextExample {
    public static void main(String[] arguments) {
        int grouped = (2 + 3) * 4;
        int ungrouped = 2 + 3 * 4;
        int bounded = Math.clamp(17, 0, 10);
        double distance = Math.hypot(3, 4);

        StringBuilder report = new StringBuilder(32);
        report.append("ace");
        show("append", report);
        report.insert(1, "B");
        show("insert", report);
        report.delete(2, 3);
        show("delete", report);
        report.deleteCharAt(2);
        show("deleteCharAt", report);
        report.replace(0, 2, "Java");
        show("replace", report);
        report.reverse();
        show("reverse", report);
        report.setLength(2);
        show("setLength", report);

        String snapshot = report.toString();
        report.append("!");
        StringBuilder sameText = new StringBuilder("av!");

        System.out.println("snapshot=" + snapshot + ", builder=" + report);
        System.out.println("builder.equals(sameText)=" + report.equals(sameText));
        System.out.println("contentEquals=" + report.toString().equals(sameText.toString()));
        System.out.println("math=" + grouped + "/" + ungrouped + "/" + bounded + "/" + distance);
    }

    private static void show(String operation, StringBuilder builder) {
        System.out.println(operation + "=" + builder
                + " (length=" + builder.length() + ", capacity=" + builder.capacity() + ")");
    }
}