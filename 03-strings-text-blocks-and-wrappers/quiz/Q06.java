// expect: output
// > 3 5 2
// > 0 3
// > KB-21||12
public class Q06 {
    public static void main(String[] args) {
        String row = "KB-21,,12,,";
        String version = "21.0.2";
        System.out.println(row.split(",").length + " " + row.split(",", -1).length + " " + row.split(",", 2).length);
        System.out.println(version.split(".").length + " " + version.split("\\.").length);
        System.out.println(String.join("|", row.split(",")));
    }
}
