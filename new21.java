import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        double temp, newTemp;
        String unit;

        System.out.print("Enter the temperature: ");
        temp = scanner.nextDouble();

        System.out.print("Convert to Celsius or Fahrenheit? (C or F): ");
        unit = scanner.next().toUpperCase();

        if (unit.equals("C")) {
            newTemp = (temp - 32) * 5.0 / 9.0;
            System.out.printf("%.1f°C%n", newTemp);
        } else if (unit.equals("F")) {
            newTemp = (temp * 9.0 / 5.0) + 32;
            System.out.printf("%.1f°F%n", newTemp);
        } else {
            System.out.println("Invalid unit. Please enter C or F.");
        }

        scanner.close();
    }
}
