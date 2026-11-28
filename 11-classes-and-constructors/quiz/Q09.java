// expect: output
// > int long int Object Integer Object
public class Q09 {
    static class Price {
        String kind;

        Price(int cents) {
            kind = "int";
        }

        Price(long cents) {
            kind = "long";
        }

        Price(Integer cents) {
            kind = "Integer";
        }

        Price(Object cents) {
            kind = "Object";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Price(5).kind + " " + new Price(5L).kind + " " + new Price('5').kind
                + " " + new Price("5").kind + " " + new Price(Integer.valueOf(5)).kind + " " + new Price(5.0).kind);
    }
}
