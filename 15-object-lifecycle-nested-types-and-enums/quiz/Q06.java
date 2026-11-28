// expect: output
// > A1x A2y B1z
public class Q06 {
    interface Labeler {
        String label(String text);
    }

    static Labeler make(String prefix) {
        int[] counter = {0};
        return new Labeler() {
            @Override
            public String label(String text) {
                counter[0]++;
                return prefix + counter[0] + text;
            }
        };
    }

    public static void main(String[] args) {
        Labeler a = make("A");
        Labeler b = make("B");
        System.out.println(a.label("x") + " " + a.label("y") + " " + b.label("z"));
    }
}
