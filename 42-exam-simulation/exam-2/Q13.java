// objective: Handling Exceptions
// key: A, E
// expect: output
// > true false false false true
import java.io.IOException;

public class Q13 {
    public static void main(String[] args) {
        Throwable arithmetic = new ArithmeticException();
        Throwable io = new IOException();
        Throwable wrapped = new Exception("outer", new Error("inner"));
        Throwable overflow = new StackOverflowError();
        Throwable format = new NumberFormatException();
        boolean a = arithmetic instanceof RuntimeException;
        boolean b = io instanceof RuntimeException;
        boolean c = wrapped.getCause() instanceof Exception;
        boolean d = overflow instanceof Exception;
        boolean e = format instanceof IllegalArgumentException;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
