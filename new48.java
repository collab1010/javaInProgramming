import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int[] numbers = {1, 9, 2, 8, 3, 5, 4};
        String[] fruits = {"apple", "orange", "banana"};
        String[] foods = new String[3];

        boolean isFound = false;
        String target;

        System.out.print("Enter fruit to search for: ");
        target = scanner.nextLine();

        for (String fruit : fruits) {
            if (fruit.equalsIgnoreCase(target)) {
                isFound = true;
                break;
            }
        }

        if (isFound) {
            System.out.println("Found " + target + " in fruits!");
        } else {
            System.out.println(target + " was not found in fruits.");
        }

        for (int i = 0; i < foods.length; i++) {
            System.out.print("Enter a food: ");
            foods[i] = scanner.nextLine();
        }

        scanner.close();
    }
}
