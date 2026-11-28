// expect: does not compile
// message: '(' expected
public class Trap03 {
    public static void main(String[] args) {
        int age = 15;
        if age < 18 {
            System.out.println("Under age");
        }
    }
}
