import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        // Compound interest calculator
        Scanner scanner = new Scanner(System.in);
        double principal, rate, amount;
        int timeCompounded, years;

        System.out.print("Enter the principal amount: ");
        principal = scanner.nextDouble();

        System.out.print("Enter the interest rate (in %): ");
        rate = scanner.nextDouble() / 100.0;

        System.out.print("Enter the # of times compounded per year: ");
        timeCompounded = scanner.nextInt();

        System.out.print("Enter the # of years: ");
        years = scanner.nextInt();

        amount = principal * Math.pow(1 + rate / timeCompounded, timeCompounded * years);

        System.out.println("The amount after " + years + " years is: $" + amount);
        System.out.printf("The amount after %d years is: $%.2f%n", years, amount);

        scanner.close();
    }
}
