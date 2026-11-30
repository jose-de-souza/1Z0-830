// expect: output
// > false ITEM PARCEL 1
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class Q12 {
    @interface Audited {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Stored {
        String table() default "ITEM";
    }

    @Audited
    @Stored
    record Item(String code) {
    }

    @Audited
    @Stored(table = "PARCEL")
    record Parcel(String code) {
    }

    public static void main(String[] args) {
        System.out.println(Item.class.isAnnotationPresent(Audited.class) + " "
                + Item.class.getAnnotation(Stored.class).table() + " "
                + Parcel.class.getAnnotation(Stored.class).table() + " "
                + Parcel.class.getAnnotations().length);
    }
}
