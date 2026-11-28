// expect: output
// > 1
public class Trap09Fixed {
    public static void main(String[] args) {
        int tier = 2;
        switch (tier) {
            case 1:
                int bonus = 5;
                System.out.println(bonus);
                break;
            case 2:
                bonus = 1;
                System.out.println(bonus);
        }
    }
}
