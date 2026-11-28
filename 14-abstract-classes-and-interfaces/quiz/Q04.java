// expect: does not compile
// message: Broken is not abstract
// message: Wrong is not abstract
// message: 2 errors
public class Q04 {
    abstract static class Fee {
        abstract long cents();

        long doubled() {
            return cents() * 2;
        }
    }

    static class Flat extends Fee {
        long cents() {
            return 5;
        }
    }

    static class Broken extends Fee {
    }

    abstract static class Partial extends Fee {
    }

    static class Deep extends Partial {
        long cents() {
            return 1;
        }
    }

    static class Wrong extends Fee {
        long cents(int extra) {
            return 1;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Flat().doubled() + new Deep().doubled());
    }
}
