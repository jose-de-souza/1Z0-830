package shop.web;

import shop.stock.api.Stock;

public class Main {
    public static void main(String[] args) {
        Module web = Main.class.getModule();
        Module stock = Stock.class.getModule();
        System.out.println(stock.isExported("shop.stock.api") + " " + stock.isExported("shop.stock.api", web) + " "
                + stock.isExported("shop.stock.internal", web) + " " + web.canRead(stock) + " "
                + stock.canRead(web) + " " + web.canRead(Object.class.getModule()));
    }
}
