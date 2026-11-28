// expect: throws java.lang.NullPointerException
// > EU EU
public class Q03 {
    static class Config {
        static String region = "EU";
        String code = "X";

        static String region() {
            return region;
        }
    }

    public static void main(String[] args) {
        Config config = null;
        System.out.println(config.region + " " + config.region());
        System.out.println(config.code);
        System.out.println("done");
    }
}
