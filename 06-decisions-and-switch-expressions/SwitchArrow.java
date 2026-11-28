/** Shows the arrow form of switch: one rule runs, nothing falls through. */
public class SwitchArrow {
    public static void main(String[] args) {
        System.out.println(days(6) + " | " + days(7) + " | " + days(3) + " | " + days(1));
    }

    static String days(int day) {
        String result = "";
        switch (day) {
            case 6, 7 -> result = "weekend";
            case 1 -> {
                result = "Mon";
                result += "day";
            }
            default -> result = "weekday";
        }
        return result;
    }
}
