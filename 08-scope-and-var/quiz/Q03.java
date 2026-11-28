// expect: does not compile
// message: variable x might not have been initialized
// message: 2 errors
public class Q03 {
    static int a(boolean flag) {
        int x;
        if (flag) {
            x = 1;
        } else {
            x = 2;
        }
        return x;
    }

    static int b(boolean flag) {
        int x;
        if (flag) {
            x = 1;
        }
        return x;
    }

    static int c(int n) {
        int x;
        switch (n) {
            case 1 -> x = 1;
            default -> x = 0;
        }
        return x;
    }

    static int d(int n) {
        int x;
        for (int i = 0; i < n; i++) {
            x = i;
        }
        return x;
    }

    static int e() {
        int x;
        while (true) {
            x = 5;
            break;
        }
        return x;
    }

    public static void main(String[] args) {
        System.out.println(a(true) + b(true) + c(1) + d(1) + e());
    }
}
