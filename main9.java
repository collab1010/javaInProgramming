import java.util.Random;
import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        int number1, number2, number3;
        double number4, number5, number6;

        number1 = random.nextInt(1, 100);
        number2 = random.nextInt(1, 100);
        number3 = random.nextInt(1, 100);
        number4 = random.nextDouble(1.00, 100.00);
        number5 = random.nextDouble(1.00, 100.00);
        number6 = random.nextDouble(1.00, 100.00);

        boolean isHeads;
        isHeads = random.nextBoolean();

        String name;
        int age;
        boolean isStudent;

        System.out.println("First generated integer number: " + number1 +
                "\nSecond generated integer number: " + number2 +
                "\nThird generated integer number: " + number3);

        System.out.println("First generated double number: " + number4 +
                "\nSecond generated double number: " + number5 +
                "\nThird generated double number: " + number6);

        System.out.print("Enter your name: ");
        name = scanner.nextLine();

        System.out.print("Enter your age: ");
        age = scanner.nextInt();

        System.out.print("Are you a student (true/false): ");
        isStudent = scanner.nextBoolean();

        // Group 1
        if (name.isEmpty()) {
            System.out.println("You didn't enter your name");
        } else {
            System.out.println("Hello " + name + "!");
        }

        if (isHeads) {
            System.out.println("Heads");
        } else {
            System.out.println("Tails");
        }

        // Group 2
        if (age >= 65) {
            System.out.println("You are a senior!");
        } else if (age >= 18) {
            System.out.println("You are an adult!");
        } else if (age < 0) {
            System.out.println("You have not been born yet!");
        } else {
            System.out.println("You are a child!");
        }

        // Group 3
        if (isStudent) {
            System.out.println("You are a student!");
        } else {
            System.out.println("You are not a student");
        }

        scanner.close();
    }
}
