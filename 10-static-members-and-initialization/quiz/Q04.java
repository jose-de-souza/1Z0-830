// expect: does not compile
// message: return units;
// message: return this.units;
// message: return b();
// message: 3 errors
public class Q04 {
    int units = 5;
    static int limit = 10;

    static int a() {
        return units;
    }

    int b() {
        return limit + units;
    }

    static int c() {
        return new Q04().units;
    }

    static int d() {
        return this.units;
    }

    int e() {
        return c() + limit;
    }

    static int f() {
        return b();
    }

    public static void main(String[] args) {
        System.out.println(c());
    }
}
