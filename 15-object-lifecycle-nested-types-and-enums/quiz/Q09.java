// expect: output
// > 19 * 2
public class Q09 {
    enum Op {
        ADD {
            @Override
            int apply(int a, int b) {
                return a + b;
            }
        },
        MUL {
            @Override
            int apply(int a, int b) {
                return a * b;
            }
        };

        abstract int apply(int a, int b);

        String symbol() {
            return switch (this) {
                case ADD -> "+";
                case MUL -> "*";
            };
        }
    }

    public static void main(String[] args) {
        int result = 0;
        for (Op op : Op.values()) {
            result += op.apply(3, 4);
        }
        System.out.println(result + " " + Op.MUL.symbol() + " " + Op.valueOf("ADD").apply(1, 1));
    }
}
