// expect: does not compile
// message: String b = payable.reference();
// message: Auditable c = payable;
// message: String d = auditable.note();
// message: 3 errors
public class Q10 {
    interface Payable {
        long cents();
    }

    interface Auditable {
        String reference();
    }

    static class Invoice implements Payable, Auditable {
        public long cents() {
            return 100;
        }

        public String reference() {
            return "INV-1";
        }

        String note() {
            return "net 30";
        }
    }

    public static void main(String[] args) {
        Invoice invoice = new Invoice();
        Payable payable = invoice;
        Auditable auditable = invoice;
        long a = payable.cents();
        String b = payable.reference();
        Auditable c = payable;
        String d = auditable.note();
        Object e = payable;
        System.out.println(a + b + c + d + e);
    }
}
