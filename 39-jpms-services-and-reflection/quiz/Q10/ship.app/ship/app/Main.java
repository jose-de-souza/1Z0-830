package ship.app;

import java.lang.reflect.Field;
import ship.data.Parcel;

public class Main {
    public static void main(String[] args) throws ReflectiveOperationException {
        Parcel parcel = new Parcel();
        System.out.print(Parcel.class.getFields().length + " ");
        System.out.print(Parcel.class.getDeclaredFields().length + " ");
        Field grams = Parcel.class.getDeclaredField("grams");
        System.out.print(grams.getName() + " ");
        grams.setAccessible(true);
        System.out.println(grams.getInt(parcel));
    }
}
