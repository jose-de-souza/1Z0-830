// expect: output
// > 0 2 1
public class Q10 {
    static int shared;
    int own;

    void add() {
        shared++;
        own++;
    }

    static void reset(Q10 target) {
        shared = 0;
        target.own = 0;
        target = new Q10();
        target.own = 9;
    }

    public static void main(String[] args) {
        Q10 a = new Q10();
        Q10 b = new Q10();
        a.add();
        a.add();
        b.add();
        reset(a);
        b.add();
        System.out.println(a.own + " " + b.own + " " + shared);
    }
}
