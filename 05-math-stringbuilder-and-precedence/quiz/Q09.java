// expect: output
// > 5532323 7 1 0
public class Q09 {
    public static void main(String[] args) {
        StringBuilder a = new StringBuilder(5);
        StringBuilder b = new StringBuilder("5");
        StringBuilder c = new StringBuilder('5');
        a.append(2 + 3).append('2' + 3).append("2" + 3).append('2').append(3);
        System.out.println(a + " " + a.length() + " " + b.length() + " " + c.length());
    }
}
