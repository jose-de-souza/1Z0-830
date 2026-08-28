public class SnackVote {
    public static void main(String[] arguments) {
        String[] snacks = {"popcorn", "chocolate", "apples", "pretzels"};

        System.out.println("The snack candidates are:");
        for (String snack : snacks) {
            System.out.println("- " + snack);
        }

        System.out.println("My vote goes to " + snacks[1] + ".");
    }
}