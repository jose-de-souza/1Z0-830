package route.app;

import geo.distance.Distance;

public class Main {
    public static void main(String[] args) {
        int[][] stops = {{0, 0}, {30, 40}, {30, 100}, {0, 0}};
        int total = 0;
        for (int i = 1; i < stops.length; i++) {
            int leg = Distance.km(stops[i - 1][0], stops[i - 1][1], stops[i][0], stops[i][1]);
            System.out.println("leg " + i + ": " + leg + " km");
            total += leg;
        }
        System.out.println("route: " + total + " km");

        Module library = Distance.class.getModule();
        System.out.println(library.getName() + " automatic=" + library.getDescriptor().isAutomatic() + " modules="
                + ModuleLayer.boot().modules().stream().map(Module::getName).filter(name -> !name.startsWith("j")).sorted()
                        .toList());
    }
}
