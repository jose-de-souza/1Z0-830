// expect: output
// > 3 21
public class Q08 {
    private int secret = 1;

    static class Inner {
        private int hidden = 2;

        int read(Q08 outer) {
            return outer.secret + hidden;
        }
    }

    int read(Inner inner) {
        return secret + inner.hidden * 10;
    }

    public static void main(String[] args) {
        System.out.println(new Inner().read(new Q08()) + " " + new Q08().read(new Inner()));
    }
}
