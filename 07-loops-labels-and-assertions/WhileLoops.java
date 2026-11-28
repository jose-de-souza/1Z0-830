/** Shows while, which tests first, and do-while, which tests afterwards. */
public class WhileLoops {
    public static void main(String[] args) {
        int stock = 3;
        while (stock > 0) {
            System.out.print(stock + " ");
            stock--;
        }
        System.out.println("| stock " + stock);

        int tries = 0;
        while (tries > 0) {
            tries--;
        }
        do {
            tries++;
        } while (tries < 0);
        System.out.println("tries " + tries);

        int number = 10;
        int steps = 0;
        while (number != 1) {
            number = number % 2 == 0 ? number / 2 : 3 * number + 1;
            steps++;
        }
        System.out.println("steps " + steps);
    }
}
