package shop.web;

import shop.stock.api.Stock;

/** Uses the exported package of another module and asks the modules about themselves. */
public class Main {
    public static void main(String[] args) {
        Module web = Main.class.getModule();
        Module stock = Stock.class.getModule();
        System.out.println(Stock.available("KB-21"));
        System.out.println(web.getName() + " " + stock.getName() + " " + String.class.getModule().getName());
        System.out.println(web.isNamed() + " " + web.canRead(stock) + " " + stock.canRead(web) + " "
                + web.canRead(String.class.getModule()));
        System.out.println(stock.isExported("shop.stock.api") + " " + stock.isExported("shop.stock.internal") + " "
                + stock.getPackages().contains("shop.stock.internal"));
    }
}
