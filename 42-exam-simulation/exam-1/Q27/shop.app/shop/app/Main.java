package shop.app;

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import shop.model.Price;

public class Main {
    public static void main(String[] args) throws ReflectiveOperationException {
        Module api = Price.class.getModule();
        Module app = Main.class.getModule();
        System.out.print(api.isExported("shop.model") + " " + api.isExported("shop.model", app) + " "
                + api.isOpen("shop.model", app) + " ");
        Field cents = Price.class.getDeclaredField("cents");
        try {
            cents.setAccessible(true);
            System.out.println(cents.getInt(new Price()));
        } catch (InaccessibleObjectException e) {
            System.out.println("refused");
        }
    }
}
