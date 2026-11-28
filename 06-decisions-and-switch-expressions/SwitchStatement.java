/** Shows the colon form of switch: entry at a label, then fall-through. */
public class SwitchStatement {
    public static void main(String[] args) {
        System.out.println(days(6) + " | " + days(7) + " | " + days(3) + " | " + days(1));
        System.out.println(minutes("express") + " " + minutes("standard") + " " + minutes("pickup"));
    }

    @SuppressWarnings("fallthrough")
    static String days(int day) {
        String result = "";
        switch (day) {
            case 6:
                result += "Sat ";
            case 7:
                result += "weekend ";
                break;
            default:
                result += "weekday ";
            case 1:
                result += "Mon ";
        }
        return result.strip();
    }

    static int minutes(String speed) {
        final String fast = "express";
        switch (speed) {
            case fast:
                return 30;
            case "standard":
                return 120;
            default:
                return 0;
        }
    }
}
