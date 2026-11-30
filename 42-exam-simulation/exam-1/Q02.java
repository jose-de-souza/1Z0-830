// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: D
// expect: output
// > 2:7:14:true
public class Q02 {
    public static void main(String[] args) {
        String block = """
              KB-21
            Keyboard \
            black
              """;
        String[] lines = block.split("\n");
        System.out.println(lines.length + ":" + lines[0].length() + ":" + lines[1].length() + ":"
                + block.endsWith("\n"));
    }
}
