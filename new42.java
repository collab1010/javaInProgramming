import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String name = "Bro";
        int age = 25;

        happyBirthday(name, age);

        scanner.close();
    }

    static void happyBirthday(String name, int age) {
        System.out.println("Happy birthday to you!");
        System.out.printf("Happy birthday Dear %s!%n", name);
        System.out.printf("You are %d years old!%n", age);
        System.out.println("Happy birthday to you!");
    }
}
