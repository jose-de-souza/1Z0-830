// objective: Using Object-Oriented Concepts in Java
// key: D
// expect: output
// > s NEW -1 true IAE
public class Q26 {
    enum Status {
        NEW, PAID, SHIPPED;

        Status next() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    public static void main(String[] args) {
        Status status = Status.valueOf("PAID");
        String code = switch (status.next()) {
            case NEW -> "n";
            case PAID -> "p";
            case SHIPPED -> "s";
        };
        String text = code + " " + Status.SHIPPED.next() + " " + status.compareTo(Status.SHIPPED) + " " + (status == Status.PAID);
        try {
            text += " " + Status.valueOf("paid");
        } catch (IllegalArgumentException e) {
            text += " IAE";
        }
        System.out.println(text);
    }
}
