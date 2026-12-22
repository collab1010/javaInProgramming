import java.util.Arrays;
import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String[] fruits = {"apple", "orange", "banana", "coconut"};
        fruits[0] = "pineapple";

        int numOfFruits = fruits.length;
        System.out.println("Number of fruits: " + numOfFruits);

        for (int i = 0; i < fruits.length; i++) {
            System.out.print(fruits[i] + " ");
        }
        System.out.println();

        Arrays.sort(fruits);
        for (String fruit : fruits) {
            System.out.println(fruit);
        }

        scanner.close();
    }
}
