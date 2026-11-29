// expect: does not compile
// message: unreported exception InterruptedException; must be caught or declared to be thrown
public class Trap03 {
    public static void main(String[] args) {
        Thread.sleep(10);
        System.out.println("awake");
    }
}
