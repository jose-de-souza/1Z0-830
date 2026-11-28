/** Shows what an assert statement does with and without the -ea option. */
public class Assertions {
    public static void main(String[] args) {
        int checked = 0;
        assert ++checked > 0 : "never shown";
        System.out.println("checked = " + checked);

        try {
            assert checked > 5 : "checked is only " + checked;
            System.out.println("no assertion failed");
        } catch (AssertionError error) {
            System.out.println("AssertionError: " + error.getMessage());
        }
    }
}
