import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String[][] groceries = {
            {"apple", "orange", "banana"},
            {"potato", "onion", "carrot"},
            {"chicken", "pork", "beef", "fish"}
        };

        groceries[2][1] = "celery";

        for (String[] foods : groceries) {
            for (String food : foods) {
                System.out.print(food + " ");
            }
            System.out.println();
        }

        scanner.close();
    }
}
