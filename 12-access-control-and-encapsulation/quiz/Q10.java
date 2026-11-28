// expect: output
// > 8 8 8
public class Q10 {
    static final class Route {
        private final int[] stops;

        Route(int[] stops) {
            this.stops = stops;
        }

        int[] stops() {
            return stops.clone();
        }

        int first() {
            return stops[0];
        }
    }

    public static void main(String[] args) {
        int[] data = {1, 2};
        Route route = new Route(data);
        route.stops()[0] = 5;
        data[0] = 8;
        System.out.println(route.first() + " " + route.stops()[0] + " " + data[0]);
    }
}
