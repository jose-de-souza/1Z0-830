// expect: does not compile
// message: incompatible types: String cannot be converted to int
public class Trap02 {
    public static void main(String[] args) {
        int age = "eighteen";
        System.out.println(age);
    }
}
