import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter the day of the week: ");
        String day = scanner.nextLine().trim();

        if (day.equalsIgnoreCase("Monday") ||
            day.equalsIgnoreCase("Tuesday") ||
            day.equalsIgnoreCase("Wednesday") ||
            day.equalsIgnoreCase("Thursday") ||
            day.equalsIgnoreCase("Friday")) {
            System.out.println("It is a weekday");
        } else if (day.equalsIgnoreCase("Saturday") ||
                   day.equalsIgnoreCase("Sunday")) {
            System.out.println("It is the weekend");
        } else {
            System.out.println(day + " is not a day");
        }

        scanner.close();
    }
}
