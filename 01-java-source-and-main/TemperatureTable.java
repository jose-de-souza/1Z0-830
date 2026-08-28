public class TemperatureTable {
    public static void main(String[] arguments) {
        System.out.println("Fahrenheit  Celsius");

        for (int fahrenheit = 0; fahrenheit <= 300; fahrenheit += 20) {
            double celsius = (5.0 / 9.0) * (fahrenheit - 32);
            System.out.printf("%10d  %7.1f%n", fahrenheit, celsius);
        }
    }
}