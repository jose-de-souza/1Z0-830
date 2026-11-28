// expect: output
// > -10
public class Trap07Fixed {
    public static void main(String[] args) {
        byte level = 10;
        level = (byte) -level;
        System.out.println(level);
    }
}
