// expect: throws java.lang.ClassCastException
public class Trap07 {
    interface Trackable {
        String code();
    }

    static class Payment {
    }

    public static void main(String[] args) {
        Payment payment = new Payment();
        Trackable trackable = (Trackable) payment;
        System.out.println(trackable.code());
    }
}
