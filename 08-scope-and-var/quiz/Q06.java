// expect: output
// > 12 n=14.5 12.0
public class Q06 {
    public static void main(String[] args) {
        var count = 10;
        var price = 2.5;
        var label = "n=";
        count += price;
        label += count + price;
        var result = count > 10 ? count : price;
        System.out.println(count + " " + label + " " + result);
    }
}
