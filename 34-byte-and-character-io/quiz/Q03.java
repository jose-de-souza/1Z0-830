// expect: does not compile
// message: var b = new BufferedReader(new FileInputStream(name));
// message: var d = new BufferedInputStream(new FileReader(name));
// message: var f = new BufferedWriter(new FileOutputStream(name));
// message: 3 errors
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

public class Q03 {
    public static void main(String[] args) throws IOException {
        String name = "orders.csv";
        var a = new BufferedReader(new FileReader(name));
        var b = new BufferedReader(new FileInputStream(name));
        var c = new InputStreamReader(new FileInputStream(name));
        var d = new BufferedInputStream(new FileReader(name));
        var e = new PrintWriter(new FileOutputStream(name));
        var f = new BufferedWriter(new FileOutputStream(name));
        System.out.println("" + a + b + c + d + e + f);
    }
}
