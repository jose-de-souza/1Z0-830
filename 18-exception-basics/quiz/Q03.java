// expect: does not compile
// message: exception FileNotFoundException has already been caught
// message: exception FileNotFoundException is never thrown in body of corresponding try statement
// message: unreported exception IOException; must be caught or declared to be thrown
// message: 3 errors
import java.io.FileNotFoundException;
import java.io.IOException;

public class Q03 {
    static void read() throws IOException {
        System.out.println("read");
    }

    static void one() {
        try {
            read();
        } catch (IOException problem) {
            System.out.println("one");
        } catch (FileNotFoundException problem) {
            System.out.println("missing");
        }
    }

    static void two() {
        try {
            System.out.println("two");
        } catch (FileNotFoundException problem) {
            System.out.println("missing");
        }
    }

    static void three() {
        try {
            System.out.println("three");
        } catch (Exception problem) {
            System.out.println("anything");
        }
    }

    static void four() {
        try {
            read();
        } catch (RuntimeException problem) {
            System.out.println("four");
        }
    }

    static void five() {
        try {
            System.out.println("five");
        } catch (IllegalStateException problem) {
            System.out.println("state");
        }
    }

    public static void main(String[] args) {
        one();
        two();
        three();
        four();
        five();
    }
}
