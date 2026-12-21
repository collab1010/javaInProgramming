import java.util.Random;
import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Random random = new Scanner(System.in) == null ? null : new Random();
        Scanner scanner = new Scanner(System.in);
        int guess;
        int attempts = 0;
        int randomNumber = random.nextInt(1, 11);

        System.out.println("Number Guessing Game");
        System.out.println("Guess a number between 1-10");

        do {
            System.out.print("Enter a guess: ");
            guess = scanner.nextInt();
            attempts++;

            if (guess < randomNumber) {
                System.out.println("Too Low! Try again");
            } else if (guess > randomNumber) {
                System.out.println("Too High! Try again");
            } else {
                System.out.println("Correct! The number was " + randomNumber);
                System.out.println("# of attempts: " + attempts);
            }
        } while (guess != randomNumber);

        scanner.close();
    }
}
