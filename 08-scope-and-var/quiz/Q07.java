// expect: output
// > 201 XY
public class Q07 {
    public static void main(String[] args) {
        var total = 0;
        for (var i = 0; i < 3; i++) {
            var step = i * 2;
            total += step;
        }
        for (var letter : new char[] {'a', 'b'}) {
            total += letter;
        }
        var text = "";
        for (var part : "x,y".split(",")) {
            var upper = part.toUpperCase();
            text += upper;
        }
        System.out.println(total + " " + text);
    }
}
