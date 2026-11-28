// expect: output
// > 3 21 true
public class Q05 {
    public static void main(String[] args) {
        String block = """
                name:
                  Keyboard\s
                end\
                """;
        System.out.println(block.lines().count() + " " + block.length() + " " + block.endsWith("end"));
    }
}
