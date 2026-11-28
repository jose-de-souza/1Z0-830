// expect: does not compile
// message: variable bonus might not have been initialized
public class Trap09 {
    public static void main(String[] args) {
        int tier = 2;
        switch (tier) {
            case 1:
                int bonus = 5;
                System.out.println(bonus);
                break;
            case 2:
                bonus++;
                System.out.println(bonus);
        }
    }
}
