// expect: output
// > [KB-21, 21]
import java.util.Arrays;

public class Trap05Fixed {
    public static void main(String[] args) {
        Object[] labels = new Object[2];
        labels[0] = "KB-21";
        labels[1] = 21;
        System.out.println(Arrays.toString(labels));
    }
}
