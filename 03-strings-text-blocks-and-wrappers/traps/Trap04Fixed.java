// expect: output
// > 3
public class Trap04Fixed {
    public static void main(String[] args) {
        String version = "21.0.2";
        System.out.println(version.split("\\.").length);
    }
}
