// objective: Controlling Program Flow
// key: C
// expect: output
// > low-small medium tv out
public class Q44 {
    static String rate(String code, int stock) {
        String size = switch (code) {
            case "KB", "MS" -> "small";
            case "HD" -> stock > 5 ? "bulk" : "medium";
            default -> {
                String text = code.toLowerCase();
                yield text.isEmpty() ? "none" : text;
            }
        };
        return stock == 0 ? "out" : stock < 3 ? "low-" + size : size;
    }

    public static void main(String[] args) {
        System.out.println(rate("MS", 2) + " " + rate("HD", 5) + " " + rate("TV", 9) + " " + rate("", 0));
    }
}
