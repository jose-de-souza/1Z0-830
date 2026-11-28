// expect: output
// > not trackable
public class Trap07Fixed {
    interface Trackable {
        String code();
    }

    static class Payment {
    }

    public static void main(String[] args) {
        Payment payment = new Payment();
        if (payment instanceof Trackable trackable) {
            System.out.println(trackable.code());
        } else {
            System.out.println("not trackable");
        }
    }
}
