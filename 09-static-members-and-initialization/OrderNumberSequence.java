/** Issues order numbers from class-wide sequence state. */
public final class OrderNumberSequence {
    private static final int FIRST_NUMBER = loadFirstNumber();
    private static int nextNumber = FIRST_NUMBER;

    private OrderNumberSequence() {
    }

    private static int loadFirstNumber() {
        System.out.println("OrderNumberSequence class initialized");
        return 4_100;
    }

    public static String nextOrderNumber(String channelCode) {
        return channelCode + "-" + nextNumber++;
    }

    public static int issuedCount() {
        return nextNumber - FIRST_NUMBER;
    }
}