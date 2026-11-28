// expect: does not compile
// message: constructor is not canonical, so its first statement must invoke another constructor of class Money
public class Trap04 {
    record Money(long cents, String currency) {
        Money(long cents) {
            this.cents = cents;
            this.currency = "EUR";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Money(4_500));
    }
}
