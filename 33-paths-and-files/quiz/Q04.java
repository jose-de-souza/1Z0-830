// expect: output
// > 2 c ../b /c a/b 1
import java.nio.file.Path;

public class Q04 {
    public static void main(String[] args) {
        System.out.println(Path.of("orders/../archive/./x.txt").normalize().getNameCount() + " "
                + Path.of("a/b/../../c").normalize() + " " + Path.of("../a/../b").normalize() + " "
                + Path.of("/a/b/../../../c").normalize() + " " + Path.of("a/./b/.").normalize() + " "
                + Path.of("a/..").normalize().getNameCount());
    }
}
