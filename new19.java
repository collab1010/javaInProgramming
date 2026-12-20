import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter your email: ");
        String email = scanner.nextLine().trim();

        int atIndex = email.indexOf("@");
        if (atIndex > 0 && atIndex < email.length() - 1) {
        //        String username = email.substring(0, 6);
        //        String domain = email.subtring(7, 16);
            String username = email.substring(0, atIndex);
            String domain = email.substring(atIndex + 1);

            System.out.println("Username: " + username);
            System.out.println("Domain: " + domain);
        } else {
            System.out.println("Please enter a valid email address containing '@'.");
        }

        scanner.close();
    }
}
