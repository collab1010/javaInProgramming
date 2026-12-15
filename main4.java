import java.util.Scanner;

class main {
    public static void main(String[] args) {
        double width = 0;
        double height = 0;
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter the width: ");
        width = scanner.nextDouble();

        System.out.print("Enter the height: ");
        height = scanner.nextDouble();

        double area = width * height;
        System.out.println("The area is: " + area + " cm^2");

        scanner.close();
    }
}
