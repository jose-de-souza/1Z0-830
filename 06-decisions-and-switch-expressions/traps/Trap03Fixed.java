// expect: output
// > 1
public class Trap03Fixed {
    public static void main(String[] args) {
        int zone = 1;
        int checks = 0;
        switch (zone) {
            case 1 -> checks += 1;
            case 2 -> checks += 10;
            default -> checks += 100;
        }
        System.out.println(checks);
    }
}
