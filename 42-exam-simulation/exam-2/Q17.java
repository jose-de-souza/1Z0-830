// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: E
// expect: output
// > 21KBKB21 8 true false
public class Q17 {
    public static void main(String[] args) {
        String code = "  kb-21 ";
        code.strip();
        String clean = code.strip().toUpperCase();
        String text = clean.substring(3) + clean.substring(0, 2).repeat(2) + clean.indexOf('-') + clean.charAt(clean.length() - 1);
        System.out.println(text + " " + code.length() + " " + "".isBlank() + " " + clean.replace("K", "").isEmpty());
    }
}
