// expect: output
// > 1 kb >kb! 552
public class Q01 {
    static void update(int count, String name, StringBuilder log, int[] sizes) {
        count++;
        name += "!";
        log.append(name);
        sizes[count] = count;
        log = new StringBuilder("new");
        sizes = new int[3];
        sizes[0] = 9;
    }

    public static void main(String[] args) {
        int count = 1;
        String name = "kb";
        StringBuilder log = new StringBuilder(">");
        int[] sizes = {5, 5, 5};
        update(count, name, log, sizes);
        System.out.println(count + " " + name + " " + log + " " + sizes[0] + sizes[1] + sizes[2]);
    }
}
