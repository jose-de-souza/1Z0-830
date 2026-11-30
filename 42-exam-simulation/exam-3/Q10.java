// objective: Using Object-Oriented Concepts in Java
// key: B
// expect: output
// > STOCK:ok *SALES:6
public class Q10 {
    static abstract class Report {
        private final String title;

        Report(String title) {
            this.title = title;
        }

        final String render() {
            return header() + ":" + body();
        }

        String header() {
            return title.toUpperCase();
        }

        abstract String body();
    }

    public static void main(String[] args) {
        Report plain = new Report("stock") {
            @Override
            String body() {
                return "ok";
            }
        };
        Report fancy = new Report("sales") {
            @Override
            String body() {
                return header().length() + "";
            }

            @Override
            String header() {
                return "*" + super.header();
            }
        };
        System.out.println(plain.render() + " " + fancy.render());
    }
}
