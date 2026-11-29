package shop.billing;

import shop.orders.Orders;

public class Billing {
    private Billing() {
    }

    public static String bill() {
        return "bill for " + Orders.next();
    }

    public static void main(String[] args) {
        System.out.println(bill());
    }
}
