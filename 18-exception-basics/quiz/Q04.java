// expect: output
// > 10 20 2
public class Q04 {
    static int counter = 0;

    static int first() {
        int local = 10;
        try {
            return local;
        } finally {
            local = 20;
            counter++;
        }
    }

    static int[] second() {
        int[] box = {10};
        try {
            return box;
        } finally {
            box[0] = 20;
            counter++;
        }
    }

    public static void main(String[] args) {
        System.out.println(first() + " " + second()[0] + " " + counter);
    }
}
