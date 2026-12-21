import java.util.Random;

class Main {
    public static void main(String[] args) {
        Random random = new Random();

        for (int i = 1; i <= 10; i++) {
            System.out.println(i);
        }

        for (int i = 1; i <= 10; i += 3) {
            System.out.println(i);
        }

        for (int i = 10; i > 0; i -= 3) {
            System.out.println(i);
        }

        for (int i = 1; i > 10; i++) {
            System.out.println(i);
        }
    }
}
