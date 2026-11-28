// expect: output
// > 6
public class Trap03Fixed {
    public static void main(String[] args) {
        String text = "5";
        Integer number = Integer.valueOf(text);
        System.out.println(number + 1);
    }
}
