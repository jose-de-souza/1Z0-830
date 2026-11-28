// expect: output
// > desk opens
// > Ticket class ready
// > T-101 T-102
// > field > block > constructor
// > 2 issued
/** Model solution of the practice lab. */
public class TicketDesk {
    static class Ticket {
        static final String PREFIX;
        private static int issued;

        static {
            PREFIX = "T-";
            System.out.println("Ticket class ready");
        }

        final String id;
        final StringBuilder trace = new StringBuilder("field");

        {
            trace.append(" > block");
        }

        Ticket() {
            issued++;
            id = PREFIX + (100 + issued);
            trace.append(" > constructor");
        }

        static int issued() {
            return issued;
        }
    }

    public static void main(String[] args) {
        System.out.println("desk opens");
        Ticket first = new Ticket();
        Ticket second = new Ticket();
        System.out.println(first.id + " " + second.id);
        System.out.println(first.trace);
        System.out.println(Ticket.issued() + " issued");
    }
}
