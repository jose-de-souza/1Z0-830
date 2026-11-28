// expect: does not compile
// message: try (StringBuilder e = new StringBuilder()) {
// message: f = new Res();
// message: 2 errors
public class Q03 {
    static class Res implements AutoCloseable {
        void use() {
        }

        @Override
        public void close() {
        }
    }

    static void one() {
        try (Res a = new Res(); Res b = new Res();) {
            a.use();
            b.use();
        }
    }

    static void two() {
        Res c = new Res();
        try (c) {
            c.use();
        }
    }

    static void three() {
        try (var d = new Res()) {
            d.use();
        }
    }

    static void four() {
        try (StringBuilder e = new StringBuilder()) {
            e.append("x");
        }
    }

    static void five() {
        try (Res f = new Res()) {
            f = new Res();
            f.use();
        }
    }

    static void six() {
        try (Res g = null) {
            System.out.println(g);
        }
    }

    public static void main(String[] args) {
        one();
        two();
        three();
        four();
        five();
        six();
    }
}
