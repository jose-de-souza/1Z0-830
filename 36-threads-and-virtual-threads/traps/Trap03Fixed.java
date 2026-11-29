// expect: output
// > awake
public class Trap03Fixed {
    public static void main(String[] args) throws InterruptedException {
        Thread.sleep(10);
        System.out.println("awake");
    }
}
