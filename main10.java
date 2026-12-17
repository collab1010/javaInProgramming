import java.util.Random;
import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        System.out.println(Math.PI);
        System.out.println(Math.E);

        double result1 = Math.pow(2, 5);
        double result2 = Math.abs(-5);
        double result3 = Math.sqrt(9);
        double result4 = Math.round(3.14);
        double result5 = Math.ceil(3.14);
        double result6 = Math.floor(3.99);
        double result7 = Math.max(10, 20);
        double result8 = Math.min(10, 20);

        System.out.println(
                result1 + "\n" +
                        result2 + "\n" +
                        result3 + "\n" +
                        result4 + "\n" +
                        result5 + "\n" +
                        result6 + "\n" +
                        result7 + "\n" +
                        result8
        );

        double a, b, c;
        System.out.print("Enter the length of side A: ");
        a = scanner.nextDouble();
        System.out.print("Enter the length of side B: ");
        b = scanner.nextDouble();

        System.out.println(a + "\n" + b);

        c = Math.sqrt(Math.pow(a, 2) + Math.pow(b, 2));
        System.out.println("The hypotenuse (side c) is: " + c + " cm");

        scanner.close();
    }
}
