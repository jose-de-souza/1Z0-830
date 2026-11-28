// expect: output
// > adult
// > teenager
public class Q02 {
    public static void main(String[] args) {
        int age = 18;
        if (age < 18) {
            System.out.println("under age");
        } else {
            System.out.println("adult");
        }
        if (age >= 13 && age < 20) {
            System.out.println("teenager");
        }
    }
}
