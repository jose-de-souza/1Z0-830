// expect: output
// > 101 102 100 110
public class Q02 {
    static int orders(int stock) {
        int orders = 0;
        if (stock > 5)
            if (stock > 8)
                orders = 1;
        else
            orders = 2;
        if (stock < 3)
            orders += 10;
            orders += 100;
        return orders;
    }

    public static void main(String[] args) {
        System.out.println(orders(9) + " " + orders(6) + " " + orders(4) + " " + orders(1));
    }
}
