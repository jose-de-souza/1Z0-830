// expect: output
// > 10
public class Trap01Fixed {
    int units = 5;

    int doubled() {
        return units * 2;
    }

    public static void main(String[] args) {
        System.out.println(new Trap01Fixed().doubled());
    }
}
