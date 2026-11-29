package shop.app;

import java.lang.reflect.Field;

public class Main {
    public static void main(String[] args) throws ReflectiveOperationException {
        Class<?> type = Class.forName("shop.data.secret.Vault");
        Field code = type.getDeclaredField("code");
        code.setAccessible(true);
        Module data = type.getModule();
        System.out.println(code.get(type.getConstructor().newInstance()) + " " + data.getDescriptor().isOpen() + " "
                + data.isOpen("shop.data.secret") + " " + data.getDescriptor().exports().size());
    }
}
