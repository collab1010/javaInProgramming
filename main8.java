import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        int age = 19;

        if (age >= 18) {
            System.out.println("You are an adult!");
        } else if (age < 0) {
            System.out.println("You have not been born yet!");
        } else {
            System.out.println("You are a child!");
        }
    }
}
