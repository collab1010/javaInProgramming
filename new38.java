import java.util.Scanner;

class Main {
    public static void main(String[] args) throws InterruptedException {
        // for loop = execute some code a certain amount of times
        Scanner scanner = new Scanner(System.in);

        System.out.print("How many seconds to countdown from?: ");
        int start = scanner.nextInt();

        for (int i = start; i > 0; i--) {
            System.out.println(i);
            Thread.sleep(1000);
        }

        System.out.println("Done!");
        scanner.close();
    }
}
