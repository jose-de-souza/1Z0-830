// expect: does not compile
// message: illegal text block open delimiter sequence, missing line terminator
public class Trap05 {
    public static void main(String[] args) {
        String header = """sku,name
                """;
        System.out.println(header);
    }
}
