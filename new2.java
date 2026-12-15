import java.util.Scanner;

public class Main {
    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter your name: ");
        String name = scanner.nextLine();
        System.out.println("Enter your age: ");
        int age = scanner.nextInt();
        System.out.println("What is your GPA; ");
        double gpa = scanner.nextDouble();
        System.out.println("You are a student? (true/fasle) ");
        boolean isStudent = scanner.nextBoolean();
        System.out.println("hello " + name + ".");
        System.out.println("You are "+ age + " years old");
        System.out.println("Your gpa is: "+ gpa);
        System.out.println("Student: " + isStudent);
if(isStudent){
    System.out.println("you are enrolled as student:");
}
else{
    System.out.println("You are not enrolled.")
}

        scanner.close();
    }
}
