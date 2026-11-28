/** Shows switch as an expression: it has a value, a type, and must cover every case. */
public class SwitchExpression {
    public static void main(String[] args) {
        System.out.println(days(DestinationZone.LOCAL) + " " + days(DestinationZone.DOMESTIC)
                + " " + days(DestinationZone.INTERNATIONAL));
        System.out.println(size(0) + " " + size(2) + " " + size(50) + " " + size(500));
        System.out.println(result('A') + " " + result('B') + " " + result('F'));

        var mixed = switch (2) {
            case 1 -> 1;
            case 2 -> 2.5;
            default -> 'a';
        };
        var whole = switch (1) {
            case 1 -> 1;
            case 2 -> 2.5;
            default -> 'a';
        };
        System.out.println(mixed + " " + whole);
    }

    static int days(DestinationZone zone) {
        return switch (zone) {
            case LOCAL -> 1;
            case DOMESTIC -> 3;
            case INTERNATIONAL -> {
                int customs = 2;
                yield 7 + customs;
            }
        };
    }

    static String size(int quantity) {
        return switch (quantity) {
            case 0 -> "none";
            case 1, 2 -> "few";
            default -> quantity > 99 ? "bulk" : "many";
        };
    }

    static String result(char grade) {
        return switch (grade) {
            case 'A':
            case 'B':
                yield "pass";
            default:
                yield "fail";
        };
    }
}
