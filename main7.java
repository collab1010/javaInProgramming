import java.util.Scanner;

class Main {
    public static void main(String[] args) {

        // Increment and Decrement Operators
        int x = 1;
        x++;
        x--;
        x = x - 1;
        System.out.println(x);

        // Order of Operations [P-E-M-D-A-S]
        double result = 3 + 4 * (7 - 5) / 2.0;
        System.out.println(result);

        // Shopping Cart Program
        Scanner scanner = new Scanner(System.in);
        String item;
        double price;
        int quantity;
        String currency = "$";
        double total;

        System.out.print("What item would you like to buy?: ");
        item = scanner.nextLine();

        System.out.print("What is the price for each?: ");
        price = scanner.nextDouble();

        System.out.print("How many would you like?: ");
        quantity = scanner.nextInt();

        total = price * quantity;
        System.out.println("You have bought " + quantity + " " + item + "/s");
        System.out.println("Your total is " + currency + total);

        scanner.close();
    }
}
