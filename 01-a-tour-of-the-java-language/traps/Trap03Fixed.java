// expect: output
// > Under age
public class Trap03Fixed {
    public static void main(String[] args) {
        int age = 15;
        if (age < 18) {
            System.out.println("Under age");
        }
    }
}
