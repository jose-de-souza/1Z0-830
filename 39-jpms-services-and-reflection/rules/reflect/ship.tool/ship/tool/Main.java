package ship.tool;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import ship.data.model.Parcel;

public class Main {
    public static void main(String[] args) throws ReflectiveOperationException {
        Class<?> type = Class.forName("ship.data.model.Parcel");
        System.out.println(type == Parcel.class);

        System.out.println(Arrays.stream(type.getFields()).map(Field::getName).sorted().toList());
        System.out.println(Arrays.stream(type.getDeclaredFields()).map(Field::getName).sorted().toList());

        Object parcel = type.getConstructor().newInstance();

        Field grams = type.getDeclaredField("grams");
        grams.setAccessible(true);
        grams.setInt(parcel, 800);

        Method half = type.getDeclaredMethod("half");
        half.setAccessible(true);
        System.out.println(half.invoke(parcel));

        Method label = type.getMethod("label");
        System.out.println(label.invoke(parcel));

        Module data = type.getModule();
        System.out.println(data.isOpen("ship.data.model") + " " + data.isOpen("ship.data.model", Main.class.getModule()));
    }
}
