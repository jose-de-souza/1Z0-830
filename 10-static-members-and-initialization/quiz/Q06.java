// expect: output
// > start 7 load init 9 7
public class Q06 {
    static class Rates {
        static final int FIXED = 7;
        static final int LOADED = load();

        static {
            System.out.print("init ");
        }

        static int load() {
            System.out.print("load ");
            return 9;
        }
    }

    public static void main(String[] args) {
        System.out.print("start ");
        System.out.print(Rates.FIXED + " ");
        System.out.print(Rates.LOADED + " ");
        System.out.println(Rates.FIXED);
    }
}
