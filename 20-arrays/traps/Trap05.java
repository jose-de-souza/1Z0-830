// expect: throws java.lang.ArrayStoreException
import java.util.Arrays;

public class Trap05 {
    public static void main(String[] args) {
        Object[] labels = new String[2];
        labels[0] = "KB-21";
        labels[1] = 21;
        System.out.println(Arrays.toString(labels));
    }
}
