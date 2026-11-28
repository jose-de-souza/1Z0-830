/** Shows what a text block keeps and what it removes. */
public class TextBlocks {
    public static void main(String[] args) {
        String closedBelow = """
                sku,name
                  KB-21,Keyboard
                """;
        String closedOnLastLine = """
                sku,name
                KB-21,Keyboard""";
        String shiftedLeft = """
                sku
                name
            """;
        String escapes = """
                one \
                line, "quoted", two spaces kept:\s\s
                three quotes: \"""
                """;

        show("closed below", closedBelow);
        show("closed on last line", closedOnLastLine);
        show("delimiter shifted left", shiftedLeft);
        show("escapes", escapes);
    }

    private static void show(String label, String text) {
        System.out.println(label + ": " + text.length() + " characters, " + text.lines().count() + " lines");
        System.out.println(text.replace(' ', '.').replace("\n", "$\n"));
    }
}
