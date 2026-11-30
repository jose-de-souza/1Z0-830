// objective: Handling Exceptions
// key: C
// expect: output
// > 1 3
public class Q49 {
    static int read() {
        int value = 1;
        try {
            return value;
        } finally {
            value = 2;
        }
    }

    @SuppressWarnings("finally")
    static int write() {
        try {
            throw new IllegalStateException();
        } finally {
            return 3;
        }
    }

    public static void main(String[] args) {
        System.out.println(read() + " " + write());
    }
}
