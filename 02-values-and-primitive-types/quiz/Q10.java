// expect: output
// > long int float int String
// > 1 1.5 68 A3
public class Q10 {
    public static void main(String[] args) {
        var price = 12_999L;
        var quantity = 3;
        var total = price * quantity;
        var half = quantity / 2;
        var average = quantity / 2F;
        var letter = 'A' + quantity;
        var label = "" + 'A' + quantity;
        System.out.println(type(total) + " " + type(half) + " " + type(average)
                + " " + type(letter) + " " + type(label));
        System.out.println(half + " " + average + " " + letter + " " + label);
    }

    private static String type(int value) { return "int"; }
    private static String type(long value) { return "long"; }
    private static String type(float value) { return "float"; }
    private static String type(double value) { return "double"; }
    private static String type(char value) { return "char"; }
    private static String type(String value) { return "String"; }
}
