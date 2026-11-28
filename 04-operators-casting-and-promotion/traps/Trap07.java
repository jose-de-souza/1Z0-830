// expect: does not compile
// message: incompatible types: possible lossy conversion from int to byte
public class Trap07 {
    public static void main(String[] args) {
        byte level = 10;
        level = -level;
        System.out.println(level);
    }
}
