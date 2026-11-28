// expect: output
// > ArithmeticException
// > StringIndexOutOfBoundsException
// > NumberFormatException
// > NegativeArraySizeException
public class Q10 {
    public static void main(String[] args) {
        int[] stock = null;
        String code = "KB";
        int zero = 0;
        for (int attempt = 1; attempt <= 4; attempt++) {
            try {
                switch (attempt) {
                    case 1 -> System.out.println(stock[10 / zero]);
                    case 2 -> System.out.println(code.charAt(2));
                    case 3 -> System.out.println(Integer.parseInt(code.substring(2)));
                    default -> System.out.println(new int[zero - 1].length);
                }
            } catch (RuntimeException problem) {
                System.out.println(problem.getClass().getSimpleName());
            }
        }
    }
}
