import java.util.Objects;

public class ObjectModelExample {
    enum Status {
        NEW("N"), ACTIVE("A"), CLOSED("C");

        private final String code;

        Status(String code) {
            this.code = code;
        }

        String code() {
            return code;
        }
    }

    static final class Account {
        private final long id;
        private final String owner;

        Account(long id, String owner) {
            this.id = id;
            this.owner = Objects.requireNonNull(owner);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Account account && id == account.id;
        }

        @Override
        public int hashCode() {
            return Long.hashCode(id);
        }

        @Override
        public String toString() {
            return "Account[id=" + id + ", owner=" + owner + ']';
        }
    }

    final class Membership {
        String label(Account account) {
            return account.owner + "@" + ObjectModelExample.this.getClass().getSimpleName();
        }
    }

    public static void main(String[] arguments) {
        Account first = new Account(7, "Ada");
        Account alias = first;
        Account equal = new Account(7, "Grace");

        System.out.println(first == alias);
        System.out.println(first.equals(equal));
        System.out.println(first.hashCode() == equal.hashCode());
        System.out.println(Status.valueOf("ACTIVE").code());

        ObjectModelExample outer = new ObjectModelExample();
        Membership membership = outer.new Membership();
        System.out.println(membership.label(first));

        alias = null;
        first = null;
        System.out.println(equal);
    }
}